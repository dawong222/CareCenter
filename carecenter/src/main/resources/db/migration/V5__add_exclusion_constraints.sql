-- V4에서 EXCLUDE를 CREATE TABLE 밖에 단독 문으로 썼을 경우를 대비한 보정 마이그레이션
-- assignments 테이블이 이미 존재하므로 ALTER TABLE로 배제 제약을 추가한다
ALTER TABLE assignments ADD EXCLUDE USING gist (
    caregiver_id WITH =,
    daterange(start_date, end_date, '[]') WITH &&
) WHERE (status <> 'CANCELLED');

ALTER TABLE assignments ADD EXCLUDE USING gist (
    mother_id WITH =,
    daterange(start_date, end_date, '[]') WITH &&
) WHERE (status <> 'CANCELLED');
