# 200-Client Confirmation Scenario

Start PostgreSQL and the API, create one `PENDING` booking, obtain an administrator JWT, set `bookingId` and `adminJwt` in `200-client-confirmation.jmx`, then run:

```powershell
jmeter -n -t 200-client-confirmation.jmx -l results.jtl
```

The expected result is one successful confirmation and no more than one `CONFIRMED` or `CHECKED_IN` booking in the contested interval. Conflicts and already-transitioned responses are expected for the remaining threads.
