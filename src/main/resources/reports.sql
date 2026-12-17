
-- =====================================================
-- MINI LOAN ORIGINATION SYSTEM - SIX SQL REPORTS
-- Database: loan_origination
-- MySQL
-- =====================================================


-- REPORT 1: APPLICATION REGISTER
-- Parameters: product, product, status, status
-- Use 'ALL' to show all products/statuses.

SELECT
    l.application_id AS application_no,
    u.full_name AS customer,
    l.loan_type AS product,
    l.loan_amount AS amount,
    l.monthly_emi AS emi,
    l.status,
    l.applied_at AS submission_date
FROM loan_applications l
JOIN users u ON l.user_id = u.user_id
WHERE (? = 'ALL' OR l.loan_type = ?)
  AND (? = 'ALL' OR l.status = ?)
ORDER BY l.applied_at DESC;


-- REPORT 2A: PRODUCT PIPELINE
-- Group by product and status.

SELECT
    loan_type AS product,
    status,
    COUNT(*) AS application_count,
    SUM(loan_amount) AS total_requested_amount
FROM loan_applications
GROUP BY loan_type, status
ORDER BY loan_type, status;


-- REPORT 2B: BRANCH-WISE PRODUCT PIPELINE

SELECT
    COALESCE(branch_name, 'Not Assigned') AS branch_name,
    COALESCE(branch_code, 'N/A') AS branch_code,
    loan_type AS product,
    status,
    COUNT(*) AS application_count,
    SUM(loan_amount) AS total_requested_amount
FROM loan_applications
GROUP BY branch_name, branch_code, loan_type, status
ORDER BY branch_name, loan_type, status;


-- REPORT 3A: DAILY DISBURSEMENTS
-- Parameters: start date, end date

SELECT
    DATE(d.disbursed_at) AS disbursement_date,
    COUNT(*) AS disbursement_count,
    SUM(d.amount) AS total_disbursed
FROM disbursements d
WHERE d.disbursed_at >= ?
  AND d.disbursed_at < DATE_ADD(?, INTERVAL 1 DAY)
GROUP BY DATE(d.disbursed_at)
ORDER BY disbursement_date;


-- REPORT 3B: MONTHLY DISBURSEMENTS
-- Parameters: start date, end date

SELECT
    DATE_FORMAT(d.disbursed_at, '%Y-%m') AS disbursement_month,
    COUNT(*) AS disbursement_count,
    SUM(d.amount) AS total_disbursed
FROM disbursements d
WHERE d.disbursed_at >= ?
  AND d.disbursed_at < DATE_ADD(?, INTERVAL 1 DAY)
GROUP BY YEAR(d.disbursed_at), MONTH(d.disbursed_at)
ORDER BY YEAR(d.disbursed_at), MONTH(d.disbursed_at);


-- REPORT 3C: QUARTERLY DISBURSEMENTS
-- Parameters: start date, end date

SELECT
    CONCAT(YEAR(d.disbursed_at), '-Q',
           QUARTER(d.disbursed_at)) AS disbursement_quarter,
    COUNT(*) AS disbursement_count,
    SUM(d.amount) AS total_disbursed
FROM disbursements d
WHERE d.disbursed_at >= ?
  AND d.disbursed_at < DATE_ADD(?, INTERVAL 1 DAY)
GROUP BY YEAR(d.disbursed_at), QUARTER(d.disbursed_at)
ORDER BY YEAR(d.disbursed_at), QUARTER(d.disbursed_at);


-- REPORT 3D: BRANCH-WISE DISBURSEMENTS
-- Parameters: start date, end date

SELECT
    COALESCE(l.branch_name, 'Not Assigned') AS branch_name,
    COALESCE(l.branch_code, 'N/A') AS branch_code,
    DATE(d.disbursed_at) AS disbursement_date,
    COUNT(*) AS disbursement_count,
    SUM(d.amount) AS total_disbursed
FROM disbursements d
JOIN loan_applications l
    ON d.application_id = l.application_id
WHERE d.disbursed_at >= ?
  AND d.disbursed_at < DATE_ADD(?, INTERVAL 1 DAY)
GROUP BY
    l.branch_name,
    l.branch_code,
    DATE(d.disbursed_at)
ORDER BY disbursement_date, branch_name;


-- REPORT 4: OVERDUE REVIEWS
-- Applications pending review for more than 2 days.

SELECT
    l.application_id AS application_no,
    u.full_name AS customer,
    l.loan_amount AS amount,
    DATEDIFF(CURDATE(), DATE(l.applied_at)) AS days_waiting
FROM loan_applications l
JOIN users u ON l.user_id = u.user_id
WHERE l.status = 'UNDER_REVIEW'
  AND DATE(l.applied_at) < DATE_SUB(CURDATE(), INTERVAL 2 DAY)
ORDER BY l.applied_at ASC;


-- REPORT 5: CUSTOMERS WITHOUT ANY DISBURSEMENT
-- Each customer appears only once.

SELECT
    u.user_id,
    u.full_name AS customer,
    u.email,
    COUNT(l.application_id) AS application_count
FROM users u
JOIN loan_applications l ON u.user_id = l.user_id
WHERE NOT EXISTS (
    SELECT 1
    FROM loan_applications la
    JOIN disbursements d
        ON la.application_id = d.application_id
    WHERE la.user_id = u.user_id
)
GROUP BY u.user_id, u.full_name, u.email
ORDER BY u.full_name;


-- REPORT 6: REPEAT APPLICANTS
-- Customers with more than one application.

SELECT
    u.user_id,
    u.full_name AS customer,
    COUNT(l.application_id) AS application_count,
    SUM(l.loan_amount) AS total_requested_amount
FROM users u
JOIN loan_applications l ON u.user_id = l.user_id
GROUP BY u.user_id, u.full_name
HAVING COUNT(l.application_id) > 1
ORDER BY application_count DESC;
