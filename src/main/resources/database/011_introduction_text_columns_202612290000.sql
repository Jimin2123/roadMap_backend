-- 예전 @Lob 매핑은 자기소개 칸을 TINYTEXT(255바이트)로 만들었고, 그 뒤에는 VARCHAR(255)로 만들었습니다.
-- ddl-auto: update 는 이미 있는 칸의 크기를 바꾸지 않으므로 직접 넓힙니다. 여러 번 실행해도 안전합니다.
ALTER TABLE introduction
    MODIFY growth_process TEXT NULL,
    MODIFY strengths TEXT NULL,
    MODIFY school_life TEXT NULL,
    MODIFY motivation TEXT NULL;
