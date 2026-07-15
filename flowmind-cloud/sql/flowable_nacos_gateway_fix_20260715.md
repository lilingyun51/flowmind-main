# Flowable local startup fix

This note records the local fix for these frontend errors:

- `404 NOT_FOUND "No static resource flowable/draft/list."`
- `404 NOT_FOUND "No static resource flowable/process/list."`
- Unable to create BPMN models.

## Root cause

The browser was requesting `/flowable/**` APIs through the gateway, but the local environment was missing one or both of these pieces:

- `ruoyi-flowable` was not running on port `9308`.
- Nacos config `ruoyi-gateway-dev.yml` did not include the `/flowable/**` gateway route.
- Nacos config `ruoyi-flowable-dev.yml` had malformed text/encoding, so the Flowable service could not load its datasource config.

## Reapply on another computer

After importing the normal project SQL files, also execute:

```sql
source flowmind-cloud/sql/flowable_nacos_gateway_fix_20260715.sql;
```

Run it against the `flowmind_config` database.

Then start the required services:

- Docker dependencies: MySQL, Redis, Nacos, Kafka, Sentinel.
- Backend services: `RuoYiGatewayApplication`, `RuoYiAuthApplication`, `RuoYiSystemApplication`, `RuoYiFlowableApplication`.
- Frontend: `npm run dev -- --host 0.0.0.0 --port 8088` in `flowmind-ui`.

## IDEA startup checklist

In IDEA, make sure `RuoYiFlowableApplication` is started. If it is missing, BPMN model creation, process list, and draft list APIs will fail.

Useful checks:

```powershell
Invoke-WebRequest http://localhost:9308/actuator/health
Invoke-WebRequest http://localhost:8088/dev-api/flowable/process/list
```

The second command should not return `No static resource flowable/...`. Without a login token it may return `401`, which is normal.
