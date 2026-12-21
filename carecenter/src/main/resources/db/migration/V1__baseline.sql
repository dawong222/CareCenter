-- 배정 기간(daterange)에 배제 제약(exclusion constraint)을 걸려면 btree_gist 확장이 필요하다.
-- 확장 설치는 DB 전체에 한 번만 하면 되므로 가장 먼저 실행되는 여기에 둔다.
CREATE EXTENSION IF NOT EXISTS btree_gist;
