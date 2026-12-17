-- Migration V6: Performance indexes for dashboard queries
CREATE INDEX idx_submissions_user_status ON submissions(user_id, status);
CREATE INDEX idx_submissions_user_created ON submissions(user_id, created_at DESC);
