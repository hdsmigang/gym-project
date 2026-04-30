-- Gym Management System Schema
-- Charset: utf8mb4 / Engine: InnoDB

CREATE DATABASE IF NOT EXISTS gym_db
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE gym_db;

-- ============== Admin / Staff ==============
DROP TABLE IF EXISTS sys_gym_user;
CREATE TABLE sys_gym_user (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    username    VARCHAR(64)  NOT NULL,
    password    VARCHAR(128) NOT NULL,
    real_name   VARCHAR(64),
    role        VARCHAR(16)  NOT NULL COMMENT 'ADMIN / STAFF',
    phone       VARCHAR(20),
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '1=enabled,0=disabled',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted     TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户(管理员/员工)';

-- ============== Member ==============
DROP TABLE IF EXISTS member;
CREATE TABLE member (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    username      VARCHAR(64)  NOT NULL,
    password      VARCHAR(128) NOT NULL,
    real_name     VARCHAR(64),
    gender        TINYINT      COMMENT '1=男,2=女',
    phone         VARCHAR(20),
    email         VARCHAR(128),
    avatar        VARCHAR(255),
    birthday      DATE,
    height_cm     DECIMAL(5,1),
    weight_kg     DECIMAL(5,1),
    membership    VARCHAR(16)  COMMENT '会员等级',
    expire_date   DATE         COMMENT '会员到期日',
    status        TINYINT      NOT NULL DEFAULT 1,
    create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted       TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_member_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员';

-- ============== Equipment ==============
DROP TABLE IF EXISTS equipment;
CREATE TABLE equipment (
    id           BIGINT      NOT NULL AUTO_INCREMENT,
    name         VARCHAR(128) NOT NULL,
    category     VARCHAR(64)  COMMENT '器材分类',
    brand        VARCHAR(64),
    location     VARCHAR(128) COMMENT '场地位置',
    purchase_date DATE,
    status       VARCHAR(16)  NOT NULL DEFAULT 'NORMAL' COMMENT 'NORMAL/REPAIR/SCRAPPED',
    remark       VARCHAR(512),
    create_time  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted      TINYINT     NOT NULL DEFAULT 0,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='器材';

-- ============== Course ==============
DROP TABLE IF EXISTS course;
CREATE TABLE course (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    name         VARCHAR(128) NOT NULL,
    coach_id     BIGINT       COMMENT '教练(sys_user.id)',
    description  TEXT,
    capacity     INT          NOT NULL DEFAULT 20,
    enrolled     INT          NOT NULL DEFAULT 0,
    start_time   DATETIME     NOT NULL,
    end_time     DATETIME     NOT NULL,
    location     VARCHAR(128),
    price        DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    status       VARCHAR(16)  NOT NULL DEFAULT 'OPEN' COMMENT 'OPEN/CLOSED/FINISHED',
    create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted      TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_course_start (start_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程';

-- ============== Course Order (报名) ==============
DROP TABLE IF EXISTS course_order;
CREATE TABLE course_order (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    order_no    VARCHAR(32)  NOT NULL,
    member_id   BIGINT       NOT NULL,
    course_id   BIGINT       NOT NULL,
    amount      DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    status      VARCHAR(16)  NOT NULL DEFAULT 'PAID' COMMENT 'PAID/CANCELLED/REFUNDED',
    pay_time    DATETIME,
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted     TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_order_no (order_no),
    KEY idx_member (member_id),
    KEY idx_course (course_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程报名订单';

-- ============== Reservation (健身预约) ==============
DROP TABLE IF EXISTS reservation;
CREATE TABLE reservation (
    id           BIGINT      NOT NULL AUTO_INCREMENT,
    member_id    BIGINT      NOT NULL,
    reserve_date DATE        NOT NULL,
    time_slot    VARCHAR(32) NOT NULL COMMENT '如 09:00-10:00',
    status       VARCHAR(16) NOT NULL DEFAULT 'BOOKED' COMMENT 'BOOKED/CANCELLED/USED',
    remark       VARCHAR(255),
    create_time  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted      TINYINT     NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_reserve_member (member_id),
    KEY idx_reserve_date (reserve_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='健身时间预约';

-- ============== Chat (DeepSeek 对话历史) ==============
DROP TABLE IF EXISTS chat_message;
CREATE TABLE chat_message (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    member_id   BIGINT      NOT NULL,
    session_id  VARCHAR(64) NOT NULL,
    role        VARCHAR(16) NOT NULL COMMENT 'user/assistant/system',
    content     TEXT        NOT NULL,
    create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_chat_session (session_id),
    KEY idx_chat_member (member_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI对话消息';

-- ============== Seed Data ==============
-- 占位密码用空串; 后端 DataInitRunner 启动时会检测到不是合法 BCrypt 自动重置为 BCrypt(admin123)
INSERT INTO sys_gym_user (username, password, real_name, role)
VALUES ('admin', '', '系统管理员', 'ADMIN');
