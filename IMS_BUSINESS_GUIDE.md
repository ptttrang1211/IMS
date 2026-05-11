# IMS Business Guide

## 1. Purpose

Interview Management System (IMS) manages the recruitment lifecycle from job opening, candidate profile, interview scheduling, interview result, offer creation, and offer approval.

The system uses role-based access control so each actor only works on the business functions assigned to their role.

## 2. Roles

| Role | Main permissions |
| --- | --- |
| Admin | Manage users, view/manage core modules, approve/reject offers when needed. |
| Recruiter | Manage jobs, candidates, interview schedules, and create offers. |
| Manager | View candidates/jobs/interviews, view assigned offers only, approve or reject assigned offers. |
| Interviewer | View candidates and assigned interview schedules, submit interview results. |

## 3. Job Management

Recruiter/Admin/Manager can view the job list. Recruiter/Admin/Manager can create, update, delete, and import jobs depending on screen access.

Required job data:

| Field | Note |
| --- | --- |
| Job Title | Required |
| Start Date | Required, format `yyyy-MM-dd` |
| End Date | Required, must be after or equal to Start Date |
| Skills | Required, multiple values |
| Levels | Required, multiple values |
| Salary From/To | Required, min salary must be <= max salary |
| Benefits | Required, multiple values |
| Working Address | Required |
| Description | Required |
| Status | Usually `OPEN` when created/imported |

### Job Excel Import

Screen: `Job Management -> Import Jobs Excel`

The first sheet is read. Row 1 is treated as header. Data starts from row 2.

Expected column order:

| Column | Field | Example |
| --- | --- | --- |
| A | Job Title | Java Developer |
| B | Required Skills | JAVA,NODEJS |
| C | Start Date | 2026-05-01 |
| D | End Date | 2026-06-30 |
| E | Min Salary | 800 |
| F | Max Salary | 1500 |
| G | Benefits | LUNCH,TRAVEL |
| H | Levels | FRESHER,JUNIOR |
| I | Working Address | Hanoi |
| J | Description | Backend developer |

Imported jobs are automatically saved with status `OPEN`.

### Automatic Job Status

Every day at `00:00`, the system closes jobs whose End Date is before today and whose status is `OPEN` or `IN_PROGRESS`.

## 4. Candidate Management

Recruiter/Admin/Manager can create, update, and delete candidates. Interviewer can view candidates but cannot edit or delete them.

Required candidate data:

| Field | Note |
| --- | --- |
| Full Name | Required |
| Date of Birth | Required |
| Phone | Required |
| Email | Required, must be valid email format |
| CV | Optional upload |
| Position | Candidate target position |
| Applied Job | Optional link to a concrete job opening |
| Skills | Candidate skills |
| Recruiter Owner | Required |

When created, a candidate is automatically set to `OPEN` if no status is selected.

Delete rule: candidate can only be deleted when status is `OPEN`.

## 5. Interview Management

Recruiter/Admin/Manager can create and edit interview schedules. Interviewer submits results from the interview detail page.

Schedule fields:

| Field | Note |
| --- | --- |
| Title | Required |
| Candidate | Required |
| Recruiter Owner | Required |
| Interview Date | Required, cannot be in the past on new schedule |
| Time From/To | Required, end time must be after start time |
| Assignees | Required, maximum 4 interviewers |
| Location | Optional |
| Meeting ID | Optional |

### Interview Views

| View | Path | Purpose |
| --- | --- | --- |
| List View | `/view-interviewSchedule` | Search and manage interviews |
| Calendar View | `/interviewSchedule/calendar` | Date-based overview of interview schedules |
| Detail View | `/interviewSchedule/view/{id}` | Review details and submit result |

### Submit Result

Only assigned Interviewers can submit result.

Allowed result values:

| Result | Candidate status after submit |
| --- | --- |
| PASS | `PASSED` |
| FAIL | `FAILED_INTERVIEW` |
| CANCEL | `CANCELLED` |

After a schedule has result `PASS` or `FAIL`, it cannot be edited.

### Automatic Interview Status

Every day at `00:00`, interviews scheduled for today or earlier with status `OPEN` are moved to `IN_PROGRESS`.

Every day at `08:00`, the system sends reminder emails to assigned interviewers for interviews scheduled today.

When an interview schedule is created for a candidate linked to a job, the job is automatically moved from `OPEN` to `IN_PROGRESS`.

## 6. Offer Management

Only Recruiter can create offers.

Precondition: an offer can only be created for a candidate whose interview status is `PASS`.

When an offer is created:

1. Offer status becomes `WAITING_APPROVAL`.
2. Candidate status becomes `WAITING_APPROVAL`.
3. The selected approver is assigned to the offer.

### Manager Approval

Manager can only view and approve/reject offers assigned to them.

Admin can approve/reject offers when needed.

| Action | Before | After |
| --- | --- | --- |
| Approve | `WAITING_APPROVAL` | `APPROVED_OFFER` |
| Reject | `WAITING_APPROVAL` | `REJECT_OFFER` |

Candidate status is updated to match the final offer status.

When an offer is approved for a candidate linked to a job, the job is automatically moved to `CLOSED`.

### Offer Excel Export

Screen: `Offer Management -> Export Offers Excel`

Optional filters:

| Filter | Meaning |
| --- | --- |
| From Date | Start Due Date |
| To Date | End Due Date |

Exported file name format: `Offerlist-TX-{year}.xlsx`.

Export columns:

`Offer ID`, `Candidate`, `Position`, `Approver`, `Status`, `Contract Type`, `Level`, `Department`, `Salary`, `Due Date`, `Start Date`, `End Date`, `Note`.

## 7. Status Flow

| Step | Trigger | Status change |
| --- | --- | --- |
| Create candidate | Manual | `N/A -> OPEN` |
| Create interview | System | Candidate `OPEN -> WAITING_INTERVIEW` |
| Interview day | Scheduler 00:00 | Interview `OPEN -> IN_PROGRESS`, Candidate `IN_PROGRESS` |
| Submit PASS | Interviewer | Candidate `PASSED` |
| Create offer | Recruiter | Candidate/Offer `WAITING_APPROVAL` |
| Approve offer | Manager/Admin | Candidate/Offer `APPROVED_OFFER` |
| Reject offer | Manager/Admin | Candidate/Offer `REJECT_OFFER` |
| Job expired | Scheduler 00:00 | Job `OPEN/IN_PROGRESS -> CLOSED` |

## 8. Validation Rules

| Area | Rule |
| --- | --- |
| Job dates | End Date must be after or equal to Start Date |
| Job salary | Min Salary must be less than or equal to Max Salary |
| Candidate email | Must be valid email format |
| Interview date | New schedule date cannot be in the past |
| Interview time | End time must be after start time |
| Offer salary | Salary must be greater than 0 |
| Offer dates | End Date cannot be before Start Date |
| Offer due date | Due Date should be before or equal to Start Date |

## 9. Running and Testing

Compile:

```bash
./mvnw -DskipTests compile
```

Run tests:

```bash
./mvnw test
```

The test profile uses H2 in-memory database under `src/test/resources/application.properties`, so tests do not require local SQL Server.

For local runtime, configure SQL Server and mail settings in `src/main/resources/application.properties`.
