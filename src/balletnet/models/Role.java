package balletnet.models;

/**
 * Access roles used for Role-Based Access Control (RBAC) across Ballet Net.
 */
public enum Role {
    /** Administrative secretary role with scheduling, user, attendance, and exam permissions. */
    SECRETARY,
    /** Instructor role with syllabus tracking and student evaluation permissions. */
    TEACHER,
    /** Student or guardian role with read-only access to schedule, progress, and exams. */
    STUDENT
}