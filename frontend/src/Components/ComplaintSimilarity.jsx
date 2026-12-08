import { useState } from "react";
import "./ComplaintSimilarity.css";

function ComplaintSimilarity({
  similarComplaints = [],
  onUpvote,
  onDifferentIssue,
  onClose,
}) {
  const [upvotedIds, setUpvotedIds] = useState([]);
  const [localCounts, setLocalCounts] = useState({});
  const [pendingIds, setPendingIds] = useState([]);

  // Handle a real backend upvote
  const handleUpvote = async (complaint) => {
    const complaintId = complaint.complaintId ?? complaint.id;

    if (upvotedIds.includes(complaintId) || pendingIds.includes(complaintId)) {
      return;
    }

    setPendingIds((prev) => [...prev, complaintId]);

    try {
      const totalUpvotes = await onUpvote(complaintId);

      setUpvotedIds((prev) => [...prev, complaintId]);

      setLocalCounts((prev) => ({
        ...prev,
        [complaintId]: totalUpvotes,
      }));
    } catch (error) {
      alert(error.message || "Unable to upvote this complaint.");
    } finally {
      setPendingIds((prev) => prev.filter((id) => id !== complaintId));
    }
  };

  if (!similarComplaints || similarComplaints.length === 0) {
    return null;
  }

  return (
    <div className="similarity-overlay">
      <div className="similarity-modal">
        {/* Header */}
        <div className="similarity-header">
          <div className="similarity-header-icon">
            <i className="fa-solid fa-triangle-exclamation"></i>
          </div>

          <button
            type="button"
            className="similarity-close"
            onClick={onClose}
            aria-label="Close similarity warning"
          >
            <i className="fa-solid fa-xmark"></i>
          </button>

          <span className="similarity-tag">SIMILAR COMPLAINT FOUND</span>

          <h2>Someone has already reported this!</h2>

          <p>
            We found an existing complaint that may be related to your issue.
            Instead of creating a duplicate, you can support the existing
            complaint.
          </p>
        </div>

        {/* Complaint details */}
        <div className="similarity-content">
          <h3 className="similarity-section-title">Related Complaints</h3>

          {similarComplaints.map((complaint) => {
            const complaintId = complaint.complaintId ?? complaint.id;

            const hasUpvoted = upvotedIds.includes(complaintId);

            const count = localCounts[complaintId] ?? complaint.upvotes ?? 0;

            const location = complaint.roomOrArea ?? complaint.location;

            return (
              <div className="similarity-complaint-card" key={complaintId}>
                <div className="similarity-card-top">
                  <div>
                    <span className="similarity-category">
                      {complaint.category}
                    </span>

                    <h4>{complaint.title}</h4>
                  </div>

                  <span
                    className={`similarity-status ${
                      complaint.status?.toLowerCase() === "resolved"
                        ? "status-resolved"
                        : "status-pending"
                    }`}
                  >
                    {complaint.status}
                  </span>
                </div>

                <div className="similarity-location">
                  <i className="fa-solid fa-location-dot"></i>

                  <span>
                    {[complaint.building, complaint.floor, location]
                      .filter(Boolean)
                      .join(" · ")}
                  </span>
                </div>

                <p className="similarity-description">
                  {complaint.description}
                </p>

                <div className="similarity-card-footer">
                  <div className="similarity-upvote-count">
                    <i className="fa-solid fa-thumbs-up"></i>

                    <strong>{count}</strong>

                    <span>{count === 1 ? "Upvote" : "Upvotes"}</span>
                  </div>

                  <button
                    type="button"
                    className={`similarity-upvote-button ${
                      hasUpvoted ? "already-upvoted" : ""
                    }`}
                    onClick={() => handleUpvote(complaint)}
                    disabled={hasUpvoted || pendingIds.includes(complaintId)}
                  >
                    <i
                      className={`fa-solid ${
                        hasUpvoted ? "fa-check" : "fa-thumbs-up"
                      }`}
                    ></i>

                    {pendingIds.includes(complaintId)
                      ? "Saving..."
                      : hasUpvoted
                        ? "Upvoted"
                        : "Upvote Issue"}
                  </button>
                </div>
              </div>
            );
          })}

          {/* Information */}
          <div className="similarity-info">
            <i className="fa-solid fa-circle-info"></i>

            <p>
              Your upvote will show the admin that more students are affected by
              this issue.
            </p>
          </div>

          {/* Different issue option */}
          <div className="similarity-actions">
            <button
              type="button"
              className="similarity-back-button"
              onClick={onDifferentIssue}
            >
              <i className="fa-solid fa-arrow-left"></i>
              This Is a Different Issue
            </button>
          </div>

          <p className="similarity-footer-note">
            One student can upvote an existing complaint only once.
          </p>
        </div>
      </div>
    </div>
  );
}

export default ComplaintSimilarity;
