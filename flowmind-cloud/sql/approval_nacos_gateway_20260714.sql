-- ------------------------------------------------------------
-- Nacos and gateway config for ruoyi-approval.
-- Execute this script in database `flowmind_config`.
-- It is idempotent and can be run multiple times.
-- ------------------------------------------------------------

USE `flowmind_config`;

SET @approval_config := '# spring config
spring:
  data:
    redis:
      host: 127.0.0.1
      port: 6379
      password:
  datasource:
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
        connectionProperties: druid.stat.mergeSql\=true;druid.stat.slowSqlMillis\=5000
      datasource:
          # primary datasource
          master:
            driver-class-name: com.mysql.cj.jdbc.Driver
            url: jdbc:mysql://127.0.0.1:3306/flowmind_cloud?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8
            username: root
            password: 123456

# mybatis config
mybatis:
    # package aliases
    typeAliasesPackage: com.ruoyi.approval
    # mapper xml locations
    mapperLocations: classpath:mapper/**/*.xml

# springdoc config
springdoc:
  gatewayUrl: http://localhost:8080/${spring.application.name}
  api-docs:
    enabled: true
  info:
    title: ''Approval Module API Docs''
    description: ''Approval Module API Description''
    contact:
      name: RuoYi
      url: https://ruoyi.vip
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
VALUES (
  'ruoyi-approval-dev.yml',
  'DEFAULT_GROUP',
  @approval_config,
  MD5(@approval_config),
  NOW(),
  NOW(),
  'nacos',
  '0:0:0:0:0:0:0:1',
  '',
  '',
  'Approval module',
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

SET @approval_gateway_route := '        # approval service route
        - id: ruoyi-approval
          uri: lb://ruoyi-approval
          predicates:
            - Path=/approval-api/**
          filters:
            - StripPrefix=1
            
';

UPDATE `config_info`
SET `content` = REPLACE(`content`, '      routes:
', CONCAT('      routes:
', @approval_gateway_route)),
    `gmt_modified` = NOW()
WHERE `data_id` = 'ruoyi-gateway-dev.yml'
  AND `group_id` = 'DEFAULT_GROUP'
  AND `tenant_id` = ''
  AND `content` NOT LIKE '%id: ruoyi-approval%'
  AND `content` LIKE '%      routes:
%';

UPDATE `config_info`
SET `content` = REPLACE(`content`, 'Path=/ruoyi-approval/**', 'Path=/approval-api/**'),
    `gmt_modified` = NOW()
WHERE `data_id` = 'ruoyi-gateway-dev.yml'
  AND `group_id` = 'DEFAULT_GROUP'
  AND `tenant_id` = ''
  AND `content` LIKE '%id: ruoyi-approval%'
  AND `content` LIKE '%Path=/ruoyi-approval/**%';

UPDATE `config_info`
SET `content` = REPLACE(`content`, '      - /flowable/**
', '      - /flowable/**
      - /approval-api/**
'),
    `gmt_modified` = NOW()
WHERE `data_id` = 'ruoyi-gateway-dev.yml'
  AND `group_id` = 'DEFAULT_GROUP'
  AND `tenant_id` = ''
  AND `content` LIKE '%      - /flowable/**
%'
  AND `content` NOT LIKE '%      - /approval-api/**
%';

UPDATE `config_info`
SET `content` = REPLACE(`content`, '      - /system/notice
', '      - /system/notice
      - /approval-api/**
'),
    `gmt_modified` = NOW()
WHERE `data_id` = 'ruoyi-gateway-dev.yml'
  AND `group_id` = 'DEFAULT_GROUP'
  AND `tenant_id` = ''
  AND `content` LIKE '%      - /system/notice
%'
  AND `content` NOT LIKE '%      - /approval-api/**
%';

UPDATE `config_info`
SET `md5` = MD5(`content`)
WHERE `data_id` IN ('ruoyi-gateway-dev.yml', 'ruoyi-approval-dev.yml')
  AND `group_id` = 'DEFAULT_GROUP'
  AND `tenant_id` = '';

-- Verification helpers:
-- SELECT data_id, group_id, type, c_desc FROM config_info WHERE data_id = 'ruoyi-approval-dev.yml';
-- SELECT LOCATE('id: ruoyi-approval', content) AS approval_route_pos, LOCATE('Path=/approval-api/**', content) AS approval_path_pos, LOCATE('/approval-api/**', content) AS approval_xss_pos FROM config_info WHERE data_id = 'ruoyi-gateway-dev.yml';
