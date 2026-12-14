# Campus Placement Management System 2.0

## Functional Testing Documentation

### Testing Objectives

- Verify correct application functionality.
- Validate user inputs.
- Verify role-based authorization.
- Test database operations and transactions.
- Ensure data consistency.
- Verify exception handling.
- Test resume generation and report export.

### Testing Environment

- Java: JDK 17 or later
- Database: MySQL
- Connectivity: JDBC
- Interface: Console
- Testing Method: Manual Functional Testing

## 1. Authentication Testing

| ID | Test Case | Expected Result | Status |
|----|-----------|-----------------|--------|
| AUTH01 | Register student with valid details | Registration successful | Pending |
| AUTH02 | Register with duplicate email | Registration rejected | Pending |
| AUTH03 | Enter invalid email | Validation error | Pending |
| AUTH04 | Enter password shorter than 8 characters | Validation error | Pending |
| AUTH05 | Enter mismatched passwords | Registration rejected | Pending |
| AUTH06 | Enter invalid contact number | Validation error | Pending |
| AUTH07 | Login with correct credentials | Login successful | Pending |
| AUTH08 | Login with incorrect password | Login rejected | Pending |
| AUTH09 | Login with unregistered email | Login rejected | Pending |
| AUTH10 | Login with suspended account | Access denied | Pending |
| AUTH11 | Logout from dashboard | Main menu displayed | Pending |
| AUTH12 | Change password with valid details | Password updated | Pending |
| AUTH13 | Change password using incorrect current password | Update rejected | Pending |

## 2. Student Profile Testing

| ID | Test Case | Expected Result | Status |
|----|-----------|-----------------|--------|
| STU01 | View student profile | Correct details displayed | Pending |
| STU02 | Update personal information | Profile updated | Pending |
| STU03 | Update academic information | Academic details updated | Pending |
| STU04 | Enter CGPA greater than 10 | Input rejected | Pending |
| STU05 | Enter negative CGPA | Input rejected | Pending |
| STU06 | Enter semester greater than 12 | Input rejected | Pending |
| STU07 | Enter invalid branch choice | Input rejected | Pending |
| STU08 | Update email to an existing email | Update rejected | Pending |
| STU09 | Attempt to modify another student's profile | Access denied | Pending |

## 3. Skill Management Testing

| ID | Test Case | Expected Result | Status |
|----|-----------|-----------------|--------|
| SKL01 | Add valid skill | Skill added | Pending |
| SKL02 | Add duplicate skill | Duplicate rejected | Pending |
| SKL03 | Enter empty skill name | Input rejected | Pending |
| SKL04 | Update skill proficiency | Skill updated | Pending |
| SKL05 | Delete existing skill | Skill deleted | Pending |
| SKL06 | Delete nonexistent skill | Error displayed | Pending |
| SKL07 | Modify another student's skill | Access denied | Pending |
| SKL08 | View skills when no skills exist | No records found | Pending |

## 4. Project Management Testing

| ID | Test Case | Expected Result | Status |
|----|-----------|-----------------|--------|
| PRJ01 | Add valid project | Project added | Pending |
| PRJ02 | Add project without title | Input rejected | Pending |
| PRJ03 | Enter invalid project URL | Validation error | Pending |
| PRJ04 | Enter end date before start date | Validation error | Pending |
| PRJ05 | Leave end date empty | Project marked ongoing | Pending |
| PRJ06 | Update existing project | Project updated | Pending |
| PRJ07 | Delete existing project | Project deleted | Pending |
| PRJ08 | Modify another student's project | Access denied | Pending |

## 5. Resume Management Testing

| ID | Test Case | Expected Result | Status |
|----|-----------|-----------------|--------|
| RES01 | Create valid resume | Resume saved | Pending |
| RES02 | Edit existing resume | Resume updated | Pending |
| RES03 | Enter invalid LinkedIn URL | Validation error | Pending |
| RES04 | Enter invalid GitHub URL | Validation error | Pending |
| RES05 | Generate resume | Formatted resume displayed | Pending |
| RES06 | Export resume | TXT file created | Pending |
| RES07 | Delete current resume | Resume deleted | Pending |
| RES08 | Generate resume before creation | Error displayed | Pending |
| RES09 | Edit resume after submitting application | Submitted snapshot remains unchanged | Pending |
| RES10 | Delete resume after submitting application | Submitted snapshot remains available | Pending |

## 6. Recruiter Testing

| ID | Test Case | Expected Result | Status |
|----|-----------|-----------------|--------|
| REC01 | Register recruiter | Registration successful | Pending |
| REC02 | View recruiter profile | Correct details displayed | Pending |
| REC03 | Update recruiter profile | Profile updated | Pending |
| REC04 | Register with invalid designation | Validation error | Pending |
| REC05 | Join approved company | Company association successful | Pending |
| REC06 | Join unapproved company | Request rejected | Pending |
| REC07 | Post job without recruiter approval | Access denied | Pending |
| REC08 | Change company after creating jobs | Request rejected | Pending |
| REC09 | View another recruiter's applicants | Access denied | Pending |

## 7. Company Management Testing

| ID | Test Case | Expected Result | Status |
|----|-----------|-----------------|--------|
| COM01 | Register valid company | Company created with PENDING status | Pending |
| COM02 | Register duplicate company | Registration rejected | Pending |
| COM03 | Enter invalid company website | Validation error | Pending |
| COM04 | Enter invalid company contact | Validation error | Pending |
| COM05 | Administrator approves company | Status becomes APPROVED | Pending |
| COM06 | Administrator rejects company | Status becomes REJECTED | Pending |
| COM07 | Edit company details | Status returns to PENDING | Pending |
| COM08 | Student views approved companies | Approved companies displayed | Pending |
| COM09 | Modify unrelated company | Access denied | Pending |
| COM10 | Multiple recruiters join same approved company | Associations stored successfully | Pending |

## 8. Job Management Testing

| ID | Test Case | Expected Result | Status |
|----|-----------|-----------------|--------|
| JOB01 | Approved recruiter creates valid job | Job created with PENDING status | Pending |
| JOB02 | Enter negative salary | Input rejected | Pending |
| JOB03 | Enter maximum salary below minimum | Input rejected | Pending |
| JOB04 | Enter zero vacancies | Input rejected | Pending |
| JOB05 | Enter expired application deadline | Validation error | Pending |
| JOB06 | Enter invalid semester range | Input rejected | Pending |
| JOB07 | Administrator approves job | Job becomes approved | Pending |
| JOB08 | Administrator rejects job | Job remains unavailable | Pending |
| JOB09 | Edit job without applications | Job updated and returned to PENDING | Pending |
| JOB10 | Edit job with existing applications | Update rejected | Pending |
| JOB11 | Close job posting | Status becomes CLOSED | Pending |
| JOB12 | Edit closed job | Update rejected | Pending |
| JOB13 | Modify another recruiter's job | Access denied | Pending |
| JOB14 | Search jobs using keyword | Matching jobs displayed | Pending |
| JOB15 | Sort jobs by salary | Highest salary displayed first | Pending |
| JOB16 | Sort jobs by deadline | Earliest deadline displayed first | Pending |

## 9. Eligibility Testing

| ID | Test Case | Expected Result | Status |
|----|-----------|-----------------|--------|
| ELG01 | Student meets all requirements | Eligible | Pending |
| ELG02 | Student CGPA below requirement | Not eligible | Pending |
| ELG03 | Student semester below requirement | Not eligible | Pending |
| ELG04 | Student semester above requirement | Not eligible | Pending |
| ELG05 | Student lacks required skills | Not eligible | Pending |
| ELG06 | Student possesses all required skills | Eligible if academic requirements are satisfied | Pending |
| ELG07 | Check eligibility for closed job | Not eligible | Pending |
| ELG08 | Check eligibility for expired job | Not eligible | Pending |
| ELG09 | Check eligibility for unapproved job | Not eligible | Pending |
| ELG10 | Check eligibility for job with filled vacancies | Not eligible | Pending |

## 10. Application Management Testing

| ID | Test Case | Expected Result | Status |
|----|-----------|-----------------|--------|
| APP01 | Eligible student applies with resume | Application submitted | Pending |
| APP02 | Student applies without resume | Application rejected | Pending |
| APP03 | Ineligible student applies | Application rejected | Pending |
| APP04 | Student applies twice for same job | Duplicate application rejected | Pending |
| APP05 | Student applies for closed job | Application rejected | Pending |
| APP06 | Student applies after deadline | Application rejected | Pending |
| APP07 | Student views own applications | Applications displayed | Pending |
| APP08 | Recruiter views own job applicants | Applicants displayed | Pending |
| APP09 | Recruiter views submitted resume | Stored resume snapshot displayed | Pending |
| APP10 | Change APPLIED to UNDER_REVIEW | Status updated | Pending |
| APP11 | Change UNDER_REVIEW to SHORTLISTED | Status updated | Pending |
| APP12 | Change SHORTLISTED to SELECTED | Status updated | Pending |
| APP13 | Reject shortlisted application | Status becomes REJECTED | Pending |
| APP14 | Change finalized application status | Update rejected | Pending |
| APP15 | Select more candidates than available vacancies | Selection rejected | Pending |
| APP16 | Fill final available vacancy | Job automatically closed | Pending |
| APP17 | Access another student's application | Access denied | Pending |
| APP18 | Change another recruiter's application | Access denied | Pending |

## 11. Administrator Testing

| ID | Test Case | Expected Result | Status |
|----|-----------|-----------------|--------|
| ADM01 | Create first administrator through setup command | Administrator created | Pending |
| ADM02 | Repeat initial administrator setup | Creation rejected | Pending |
| ADM03 | Login with administrator credentials | Admin dashboard displayed | Pending |
| ADM04 | View all students | Student records displayed | Pending |
| ADM05 | Filter students by branch | Matching records displayed | Pending |
| ADM06 | Approve eligible recruiter | Recruiter approved | Pending |
| ADM07 | Approve recruiter without company | Approval rejected | Pending |
| ADM08 | Suspend student account | Account suspended | Pending |
| ADM09 | Reactivate suspended account | Account activated | Pending |
| ADM10 | Suspend administrator account | Operation rejected | Pending |
| ADM11 | Create additional administrator | Administrator created | Pending |
| ADM12 | Non-admin attempts admin operation | Access denied | Pending |

## 12. Reporting and File Handling Testing

| ID | Test Case | Expected Result | Status |
|----|-----------|-----------------|--------|
| REP01 | Generate dashboard statistics | Counts displayed correctly | Pending |
| REP02 | Generate branch-wise student count | Correct branch counts displayed | Pending |
| REP03 | Generate branch-wise placement count | Correct placement counts displayed | Pending |
| REP04 | Generate application statistics | Status-wise counts displayed | Pending |
| REP05 | Calculate placement percentage | Correct percentage displayed | Pending |
| REP06 | Calculate percentage with zero students | Returns 0.0 without error | Pending |
| REP07 | Student selected for multiple jobs | Student counted once as placed | Pending |
| REP08 | Export placement report | TXT file generated | Pending |
| REP09 | Export statistics | CSV file generated | Pending |
| REP10 | Export student records | CSV file generated | Pending |
| REP11 | Export empty student list | Appropriate error displayed | Pending |
| REP12 | Export to unavailable directory | File handling exception processed | Pending |
| REP13 | Export report | File generated outside project directory | Pending |

## 13. Database and Transaction Testing

| ID | Test Case | Expected Result | Status |
|----|-----------|-----------------|--------|
| DB01 | Connect with correct credentials | Connection successful | Pending |
| DB02 | Connect with incorrect credentials | Database error displayed | Pending |
| DB03 | Connect when MySQL is stopped | Database error displayed | Pending |
| DB04 | Insert duplicate email | Unique constraint prevents insertion | Pending |
| DB05 | Insert invalid foreign key | Database rejects operation | Pending |
| DB06 | Fail student profile insertion after user insertion | Transaction rolled back | Pending |
| DB07 | Fail recruiter association during company registration | Transaction rolled back | Pending |
| DB08 | Execute successful transaction | Changes committed | Pending |
| DB09 | Restart application | Previously stored data remains available | Pending |
| DB10 | Enter SQL injection text during login | Authentication not bypassed | Pending |
| DB11 | Attempt simultaneous selections for final vacancy | Only one selection succeeds | Pending |

## 14. Input and Exception Handling Testing

| ID | Test Case | Expected Result | Status |
|----|-----------|-----------------|--------|
| INP01 | Enter letters instead of menu number | Input requested again | Pending |
| INP02 | Enter out-of-range menu option | Input rejected | Pending |
| INP03 | Enter decimal value for integer input | Input rejected | Pending |
| INP04 | Enter invalid date format | Input requested again | Pending |
| INP05 | Enter NaN as CGPA | Input rejected | Pending |
| INP06 | Enter Infinity as salary | Input rejected | Pending |
| INP07 | Leave required input empty | Input requested again | Pending |
| INP08 | Enter invalid confirmation choice | Input requested again | Pending |
| INP09 | Cancel registration | Account not created | Pending |
| INP10 | Cancel destructive operation | Existing data remains unchanged | Pending |

## 15. Testing Summary

| Component | Status |
|-----------|--------|
| Compilation | Pending |
| Authentication | Pending |
| Student Module | Pending |
| Recruiter Module | Pending |
| Administrator Module | Pending |
| Database Connectivity | Pending |
| Validation | Pending |
| Exception Handling | Pending |
| File Export | Pending |
| Integration Testing | Pending |
| Final Evaluation | Pending |

## 16. Acceptance Criteria

The project will be considered ready for evaluation when:

- All Java files compile successfully.
- All three user roles function correctly.
- Database operations maintain data consistency.
- Invalid inputs are handled appropriately.
- Unauthorized operations are rejected.
- Submitted resume snapshots remain unchanged.
- Placement statistics are calculated correctly.
- Reports and resumes can be exported successfully.
- Generated files remain outside the maintained project directory.
- The maintained project contains no more than 50 files.

## 17. Test Evidence

Record actual console output and MySQL results after
executing the test cases.

Replace Pending with Pass or Fail based on actual
observed results.

Any failed test must be corrected and executed again.

## Conclusion

This document defines the functional and validation tests
required to evaluate the correctness, reliability and data
integrity of the Campus Placement Management System.

All test cases are currently planned tests. Successful
execution must be verified before final submission.