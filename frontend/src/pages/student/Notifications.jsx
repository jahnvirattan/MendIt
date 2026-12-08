
import { useEffect, useState } from "react";
import "./Notifications.css";

const API_URL = "http://localhost:8080/api/student/notifications";

// Get logged-in student's ID
function getStudentId() {
    const student = JSON.parse(
        sessionStorage.getItem("student") || "null"
    );

    return student?.userId ?? student?.user_id ?? student?.id;
}

// Fetch notifications from backend
async function fetchNotifications(studentId) {
    if (!studentId) {
        throw new Error("Please log in again.");
    }

    const response = await fetch(
        `${API_URL}?studentId=${studentId}`
    );

    const data = await response.json();

    if (!response.ok || !data.success) {
        throw new Error(
            data.message || "Could not load notifications."
        );
    }

    return data.notifications;
}

function Notifications() {
    const [notifications, setNotifications] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");
    const [markingId, setMarkingId] = useState(null);

    // Load notifications when page opens
    useEffect(() => {
        let ignore = false;

        fetchNotifications(getStudentId())
            .then(data => {
                if (!ignore) {
                    setNotifications(data);
                    setError("");
                }
            })
            .catch(err => {
                if (!ignore) {
                    setError(err.message);
                }
            })
            .finally(() => {
                if (!ignore) {
                    setLoading(false);
                }
            });

        return () => {
            ignore = true;
        };
    }, []);

    // Refresh notifications
    async function loadNotifications() {
        setLoading(true);
        setError("");

        try {
            const data = await fetchNotifications(getStudentId());
            setNotifications(data);
        } catch (err) {
            setError(err.message);
        } finally {
            setLoading(false);
        }
    }

    // Mark a notification as read
    async function markAsRead(notificationId) {
        try {
            setMarkingId(notificationId);

            const response = await fetch(`${API_URL}/read`, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
                    studentId: getStudentId(),
                    notificationId: notificationId
                })
            });

            const data = await response.json();

            if (!response.ok || !data.success) {
                throw new Error(
                    data.message || "Could not update notification."
                );
            }

            // Update notification on the page
            setNotifications(previous =>
                previous.map(notification =>
                    notification.notificationId === notificationId
                        ? { ...notification, isRead: true }
                        : notification
                )
            );

            setError("");

        } catch (err) {
            setError(err.message);
        } finally {
            setMarkingId(null);
        }
    }

    // Format notification date
    function formatDate(date) {
        if (!date) return "";

        return new Date(date).toLocaleString("en-IN", {
            day: "2-digit",
            month: "short",
            year: "numeric",
            hour: "2-digit",
            minute: "2-digit"
        });
    }

    // Count unread notifications
    const unreadCount = notifications.filter(
        notification => !notification.isRead
    ).length;

    return (
        <div className="notifications-page">

            <div className="notifications-heading">
                <div>
                    <span className="notifications-tag">
                        STUDENT UPDATES
                    </span>

                    <h1>Notifications</h1>

                    <p>
                        Stay updated about your complaint progress.
                    </p>
                </div>

                <div className="unread-count">
                    <strong>{unreadCount}</strong>
                    <span>Unread</span>
                </div>
            </div>

            <div className="notifications-container">

                <div className="notifications-top">
                    <h2>All Notifications</h2>

                    <button
                        onClick={loadNotifications}
                        disabled={loading}
                    >
                        ↻ Refresh
                    </button>
                </div>

                {loading ? (
                    <p className="notification-message">
                        Loading notifications...
                    </p>
                ) : error ? (
                    <div className="notification-message">
                        <p>{error}</p>

                        <button onClick={loadNotifications}>
                            Try Again
                        </button>
                    </div>
                ) : notifications.length === 0 ? (
                    <div className="notification-empty">
                        <span className="notification-bell">
                            🔔
                        </span>

                        <h3>No notifications yet</h3>

                        <p>
                            Updates about your complaints will appear here.
                        </p>
                    </div>
                ) : (
                    <div className="notification-list">

                        {notifications.map(notification => (
                            <div
                                className={`notification-card ${
                                    notification.isRead ? "read" : "unread"
                                }`}
                                key={notification.notificationId}
                            >
                                <div className="notification-icon">
                                    🔔
                                </div>

                                <div className="notification-details">
                                    <p>{notification.message}</p>

                                    <span>
                                        Complaint #{notification.complaintId}
                                    </span>

                                    <small>
                                        {formatDate(notification.createdAt)}
                                    </small>
                                </div>

                                <div className="notification-action">
                                    {notification.isRead ? (
                                        <span className="read-label">
                                            Read
                                        </span>
                                    ) : (
                                        <button
                                            onClick={() =>
                                                markAsRead(
                                                    notification.notificationId
                                                )
                                            }
                                            disabled={
                                                markingId === notification.notificationId
                                            }
                                        >
                                            {markingId === notification.notificationId
                                                ? "Updating..."
                                                : "Mark as read"}
                                        </button>
                                    )}
                                </div>
                            </div>
                        ))}

                    </div>
                )}
            </div>
        </div>
    );
}

export default Notifications;