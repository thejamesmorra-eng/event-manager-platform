-- liquibase formatted sql

-- changeset Ivan_Shibin:0005
-- comment: Добавление частичного индекса на user_id в таблицу notifications

CREATE INDEX idx_notifications_user_unread ON notifications (user_id) WHERE is_read = false;

-- rollback DROP INDEX IF EXISTS idx_notifications_user_unread;