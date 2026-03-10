-- Add case_number_sequences table

CREATE TABLE case_number_sequences (
    month_year VARCHAR(10) PRIMARY KEY,
    last_count INTEGER NOT NULL DEFAULT 0
);