import { useMemo, useState } from "react";
import EmptyState from "../components/EmptyState";
import Modal from "../components/Modal";
import StatusBadge from "../components/StatusBadge";
import { AlertTriangleIcon, PlusIcon } from "../components/Icons";
import { useToast } from "../context/ToastContext";
import useAsync from "../hooks/useAsync";
import { getErrorMessage, listingApi, moderationApi, organizationApi, userApi } from "../services/api";
import { formatDateTime, getRoleLabel } from "../utils/format";

const ISSUES = [
  {
    value: "BAD_QUALITY",
    title: "Bad food quality",
    desc: "Record feedback for a restaurant and act on the supplier.",
  },
  {
    value: "POISONED_FOOD",
    title: "Poisoned food",
    desc: "Pull the listing, flag the restaurant, and act on the supplier.",
  },
  {
    value: "DIVERTED_FOOD",
    title: "Diverted delivery",
    desc: "A volunteer kept food from reaching its destination.",
  },
];

const ACTIONS = {
  BAD_QUALITY: [
    { value: "FEEDBACK", label: "Save restaurant feedback" },
    { value: "WARNING", label: "Warn the supplier" },
    { value: "SUSPEND_ACCOUNT", label: "Suspend supplier account" },
    { value: "DELETE_ACCOUNT", label: "Delete supplier account" },
    { value: "PULL_LISTING", label: "Remove the unsafe listing" },
  ],
  POISONED_FOOD: [
    { value: "PULL_LISTING", label: "Pull the listing and flag the restaurant" },
    { value: "SUSPEND_ACCOUNT", label: "Suspend supplier account" },
    { value: "DELETE_ACCOUNT", label: "Delete supplier account" },
  ],
  DIVERTED_FOOD: [
    { value: "WARNING", label: "Warn the volunteer" },
    { value: "SUSPEND_ACCOUNT", label: "Suspend volunteer account" },
    { value: "DELETE_ACCOUNT", label: "Delete volunteer account" },
  ],
};

const EMPTY = {
  issueType: "BAD_QUALITY",
  action: "FEEDBACK",
  userId: "",
  organizationId: "",
  listingId: "",
  feedback: "",
  notes: "",
};

export default function ModerationPage() {
  const toast = useToast();
  const cases = useAsync(() => moderationApi.getAll(), []);
  const users = useAsync(() => userApi.getAll(), []);
  const organizations = useAsync(() => organizationApi.getAll(), []);
  const listings = useAsync(() => listingApi.getAll(), []);
  const [open, setOpen] = useState(false);
  const [form, setForm] = useState(EMPTY);
  const [busy, setBusy] = useState(false);
  const [filter, setFilter] = useState("ALL");

  const rows = useMemo(() => {
    const list = Array.isArray(cases.data) ? cases.data : [];
    if (filter === "ALL") return list;
    return list.filter((item) => item.issueType === filter);
  }, [cases.data, filter]);

  const accountOptions = useMemo(() => {
    const list = Array.isArray(users.data) ? users.data : [];
    const role = form.issueType === "DIVERTED_FOOD" ? "VOLUNTEER" : "DONOR";
    return list.filter((item) => item.role === role && item.status !== "DELETED");
  }, [users.data, form.issueType]);

  const listingOptions = useMemo(() => {
    const list = Array.isArray(listings.data) ? listings.data : [];
    if (!form.organizationId) return list;
    return list.filter((item) => String(item.donorOrgId) === String(form.organizationId));
  }, [listings.data, form.organizationId]);

  function updateIssue(issueType) {
    const action = ACTIONS[issueType][0].value;
    setForm((prev) => ({
      ...prev,
      issueType,
      action,
      userId: "",
    }));
  }

  function close() {
    setOpen(false);
    setForm(EMPTY);
  }

  async function submit(e) {
    e.preventDefault();
    setBusy(true);
    try {
      await moderationApi.create({
        issueType: form.issueType,
        action: form.action,
        userId: form.userId ? Number(form.userId) : null,
        organizationId: form.organizationId ? Number(form.organizationId) : null,
        listingId: form.listingId ? Number(form.listingId) : null,
        feedback: form.feedback,
        notes: form.notes,
      });
      toast.success("Safety action recorded");
      close();
      cases.reload();
      users.reload();
      organizations.reload();
      listings.reload();
    } catch (err) {
      toast.error("Could not record the action", getErrorMessage(err));
    } finally {
      setBusy(false);
    }
  }

  const needsAccount = form.action === "SUSPEND_ACCOUNT" || form.action === "DELETE_ACCOUNT" || form.issueType === "DIVERTED_FOOD";
  const needsRestaurant = form.issueType === "BAD_QUALITY";
  const needsFeedback = form.issueType === "BAD_QUALITY";

  return (
    <>
      <header className="page-header">
        <div>
          <h2 className="page-title">Safety cases</h2>
          <p className="page-subtitle">
            Remove volunteer or supplier accounts, pull poisoned food, and keep feedback on a restaurant when a donation is bad.
          </p>
        </div>
        <div className="page-actions">
          <button className="btn btn-primary" type="button" onClick={() => setOpen(true)}>
            <PlusIcon size={16} />
            New case
          </button>
        </div>
      </header>

      <div className="toolbar">
        <select className="select filter-select" value={filter} onChange={(e) => setFilter(e.target.value)}>
          <option value="ALL">All issues</option>
          <option value="BAD_QUALITY">Bad quality</option>
          <option value="POISONED_FOOD">Poisoned food</option>
          <option value="DIVERTED_FOOD">Diverted delivery</option>
        </select>
      </div>

      {cases.loading ? (
        <div className="skeleton-box" />
      ) : cases.error ? (
        <div className="banner banner-danger">{cases.error}</div>
      ) : rows.length === 0 ? (
        <EmptyState
          icon={<AlertTriangleIcon />}
          title="No safety cases yet"
          message="Open a case when food quality is poor, a donation is unsafe, or a volunteer does not deliver it."
        />
      ) : (
        <div className="table-card">
          <div className="table-wrapper">
            <table className="data-table">
              <caption>Admin safety actions</caption>
              <thead>
                <tr>
                  <th>Issue</th>
                  <th>Account</th>
                  <th>Restaurant</th>
                  <th>Feedback</th>
                  <th>Outcome</th>
                  <th>Opened</th>
                </tr>
              </thead>
              <tbody>
                {rows.map((item) => (
                  <tr key={item.caseId}>
                    <th>
                      {labelIssue(item.issueType)}
                      <span className="cell-sub">{item.listingTitle || "No listing"}</span>
                    </th>
                    <td data-label="Account">
                      {item.subjectName || "—"}
                      {item.subjectRole ? (
                        <span className="cell-sub">{getRoleLabel(item.subjectRole)} · {item.subjectEmail}</span>
                      ) : null}
                    </td>
                    <td data-label="Restaurant">{item.organizationName || "—"}</td>
                    <td data-label="Feedback">{item.feedback || item.notes || "—"}</td>
                    <td data-label="Outcome"><StatusBadge status={item.resolution} /></td>
                    <td data-label="Opened">{formatDateTime(item.createdAt)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      <Modal
        open={open}
        title="Record a safety action"
        onClose={close}
        footer={
          <>
            <button className="btn btn-secondary" type="button" onClick={close}>Cancel</button>
            <button className="btn btn-primary" type="submit" form="moderation-form" disabled={busy}>
              {busy ? "Saving…" : "Apply action"}
            </button>
          </>
        }
      >
        <form id="moderation-form" className="form-grid" onSubmit={submit}>
          <fieldset className="role-picker span-2">
            <legend>What happened</legend>
            <div className="role-options">
              {ISSUES.map((issue) => (
                <label key={issue.value} className="role-card">
                  <input
                    className="visually-hidden"
                    type="radio"
                    name="issueType"
                    value={issue.value}
                    checked={form.issueType === issue.value}
                    onChange={() => updateIssue(issue.value)}
                  />
                  <span className="role-card-title">{issue.title}</span>
                  <span className="role-card-desc">{issue.desc}</span>
                </label>
              ))}
            </div>
          </fieldset>

          <div className="field">
            <label className="field-label" htmlFor="action">Admin action</label>
            <select
              id="action"
              className="select"
              value={form.action}
              onChange={(e) => setForm({ ...form, action: e.target.value })}
            >
              {ACTIONS[form.issueType].map((action) => (
                <option key={action.value} value={action.value}>{action.label}</option>
              ))}
            </select>
          </div>

          <div className="field">
            <label className="field-label" htmlFor="userId">
              {form.issueType === "DIVERTED_FOOD" ? "Volunteer" : "Supplier account"}
              {needsAccount ? <span className="required-mark"> *</span> : null}
            </label>
            <select
              id="userId"
              className="select"
              value={form.userId}
              onChange={(e) => setForm({ ...form, userId: e.target.value })}
              required={needsAccount}
            >
              <option value="">{needsAccount ? "Select an account" : "No account action"}</option>
              {accountOptions.map((item) => (
                <option key={item.userId} value={item.userId}>
                  {item.name} · {item.email} · {item.status || "ACTIVE"}
                </option>
              ))}
            </select>
          </div>

          <div className="field">
            <label className="field-label" htmlFor="organizationId">
              Restaurant
              {needsRestaurant ? <span className="required-mark"> *</span> : null}
            </label>
            <select
              id="organizationId"
              className="select"
              value={form.organizationId}
              onChange={(e) => setForm({ ...form, organizationId: e.target.value, listingId: "" })}
              required={needsRestaurant}
            >
              <option value="">{needsRestaurant ? "Select a restaurant" : "Not tied to a restaurant"}</option>
              {(organizations.data || []).map((org) => (
                <option key={org.organizationId} value={org.organizationId}>
                  {org.name}{org.type ? ` · ${org.type}` : ""}
                </option>
              ))}
            </select>
          </div>

          <div className="field">
            <label className="field-label" htmlFor="listingId">
              Food listing
              {form.action === "PULL_LISTING" || form.issueType === "POISONED_FOOD" ? <span className="required-mark"> *</span> : null}
            </label>
            <select
              id="listingId"
              className="select"
              value={form.listingId}
              onChange={(e) => setForm({ ...form, listingId: e.target.value })}
              required={form.action === "PULL_LISTING" || form.issueType === "POISONED_FOOD"}
            >
              <option value="">Select a listing</option>
              {listingOptions.map((item) => (
                <option key={item.listingId} value={item.listingId}>
                  {item.title} · {item.donorOrgName || "Unknown kitchen"} · {item.status}
                </option>
              ))}
            </select>
          </div>

          <div className="field">
            <label className="field-label" htmlFor="feedback">
              Restaurant feedback
              {needsFeedback ? <span className="required-mark"> *</span> : null}
            </label>
            <textarea
              id="feedback"
              className="textarea"
              rows={3}
              value={form.feedback}
              onChange={(e) => setForm({ ...form, feedback: e.target.value })}
              placeholder="What was wrong with this restaurant's food?"
              required={needsFeedback}
            />
          </div>

          <div className="field">
            <label className="field-label" htmlFor="notes">Case notes</label>
            <textarea
              id="notes"
              className="textarea"
              rows={2}
              value={form.notes}
              onChange={(e) => setForm({ ...form, notes: e.target.value })}
              placeholder="Optional details for the audit log"
            />
          </div>
        </form>
      </Modal>
    </>
  );
}

function labelIssue(value) {
  return ISSUES.find((issue) => issue.value === value)?.title || value;
}
