-- ------------------------------------------------------------
-- Flowable Nacos and gateway fix for local/dev environments.
-- Execute this script in database `flowmind_config`.
-- It is idempotent and can be run multiple times.
-- ------------------------------------------------------------

USE `flowmind_config`;

SET @flowable_config := 'spring:
  data:
    redis:
      host: 127.0.0.1
      port: 6379
      password:
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://127.0.0.1:3306/flowmind_cloud?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8&nullCatalogMeansCurrent=true
    username: root
    password: 123456
    druid:
      stat-view-servlet:
        enabled: true
        loginUsername: ruoyi
        loginPassword: 123456
    dynamic:
      druid:
        initial-size: 5
        min-idle: 5
        maxActive: 20
        maxWait: 60000
        connectTimeout: 30000
        socketTimeout: 60000
        timeBetweenEvictionRunsMillis: 60000
        minEvictableIdleTimeMillis: 300000
        validationQuery: SELECT 1 FROM DUAL
        testWhileIdle: true
        testOnBorrow: false
        testOnReturn: false
        poolPreparedStatements: true
        maxPoolPreparedStatementPerConnectionSize: 20
        filters: stat,slf4j
        connectionProperties: druid.stat.mergeSql=true;druid.stat.slowSqlMillis=5000
      datasource:
        master:
          driver-class-name: com.mysql.cj.jdbc.Driver
          url: jdbc:mysql://127.0.0.1:3306/flowmind_cloud?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8&nullCatalogMeansCurrent=true
          username: root
          password: 123456
  kafka:
    bootstrap-servers: 127.0.0.1:9092
    producer:
      retries: 3
      key-serializer: org.apache.kafka.common.serialization.StringSerializer
      value-serializer: org.apache.kafka.common.serialization.StringSerializer

mybatis-plus:
  mapperPackage: com.ruoyi
  typeAliasesPackage: com.ruoyi.flowable
  mapper-locations: classpath:mapper/**/*.xml
  configuration:
    map-underscore-to-camel-case: true
    cache-enabled: false
    mapUnderscoreToCamelCase: true
    autoMappingBehavior: PARTIAL
    autoMappingUnknownColumnBehavior: NONE
    logImpl: org.apache.ibatis.logging.slf4j.Slf4jImpl

security:
  xss:
    enabled: true
    excludeUrls:
      - /system/notice
      - /model/save
      - /model/**
      - /flowable/**
';

SET @gateway_config := 'spring:
  data:
    redis:
      host: 127.0.0.1
      port: 6379
      password:
  cloud:
    gateway:
      discovery:
        locator:
          lowerCaseServiceId: true
          enabled: true
      routes:
        - id: ruoyi-flowable
          uri: lb://ruoyi-flowable
          predicates:
            - Path=/flowable/**
          filters:
            - StripPrefix=1
        - id: ruoyi-auth
          uri: lb://ruoyi-auth
          predicates:
            - Path=/auth/**
          filters:
            - CacheRequestBody
            - ValidateCodeFilter
            - StripPrefix=1
        - id: ruoyi-gen
          uri: lb://ruoyi-gen
          predicates:
            - Path=/code/**
          filters:
            - StripPrefix=1
        - id: ruoyi-job
          uri: lb://ruoyi-job
          predicates:
            - Path=/schedule/**
          filters:
            - StripPrefix=1
        - id: ruoyi-system
          uri: lb://ruoyi-system
          predicates:
            - Path=/system/**
          filters:
            - StripPrefix=1
        - id: ruoyi-file
          uri: lb://ruoyi-file
          predicates:
            - Path=/file/**
          filters:
            - StripPrefix=1
        - id: ruoyi-approval
          uri: lb://ruoyi-approval
          predicates:
            - Path=/approval-api/**
          filters:
            - StripPrefix=1

security:
  captcha:
    enabled: true
    type: math
  xss:
    enabled: true
    excludeUrls:
      - /system/notice
      - /approval-api/**
      - /model/save
      - /model/**
      - /flowable/**
  ignore:
    whites:
      - /auth/logout
      - /auth/login
      - /auth/register
      - /*/v2/api-docs
      - /*/v3/api-docs
      - /csrf

springdoc:
  webjars:
    prefix:
';

INSERT INTO `config_info` (
  `data_id`,
  `group_id`,
  `content`,
  `md5`,
  `gmt_create`,
  `gmt_modified`,
  `src_user`,
  `src_ip`,
  `app_name`,
  `tenant_id`,
  `c_desc`,
  `c_use`,
  `effect`,
  `type`,
  `c_schema`,
  `encrypted_data_key`
)
VALUES
(
  'ruoyi-flowable-dev.yml',
  'DEFAULT_GROUP',
  @flowable_config,
  MD5(@flowable_config),
  NOW(),
  NOW(),
  'nacos',
  '0:0:0:0:0:0:0:1',
  '',
  '',
  'Flowable module',
  '',
  '',
  'yaml',
  '',
  ''
),
(
  'ruoyi-gateway-dev.yml',
  'DEFAULT_GROUP',
  @gateway_config,
  MD5(@gateway_config),
  NOW(),
  NOW(),
  'nacos',
  '0:0:0:0:0:0:0:1',
  '',
  '',
  'Gateway module',
  'null',
  'null',
  'yaml',
  '',
  ''
)
ON DUPLICATE KEY UPDATE
  `content` = VALUES(`content`),
  `md5` = VALUES(`md5`),
  `gmt_modified` = NOW(),
  `src_user` = VALUES(`src_user`),
  `src_ip` = VALUES(`src_ip`),
  `c_desc` = VALUES(`c_desc`),
  `c_use` = VALUES(`c_use`),
  `effect` = VALUES(`effect`),
  `type` = VALUES(`type`),
  `c_schema` = VALUES(`c_schema`),
  `encrypted_data_key` = VALUES(`encrypted_data_key`);

-- Verification helpers:
-- SELECT data_id, group_id, type, c_desc FROM config_info WHERE data_id IN ('ruoyi-flowable-dev.yml', 'ruoyi-gateway-dev.yml');
-- SELECT LOCATE('id: ruoyi-flowable', content) AS flowable_route_pos, LOCATE('Path=/flowable/**', content) AS flowable_path_pos FROM config_info WHERE data_id = 'ruoyi-gateway-dev.yml';
