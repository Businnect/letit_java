# Changelog

## 0.0.1

- Responses with fields this SDK does not know can be read. Before, every article failed.
- Job type, category and experience values are sent the way the server reads them: `FULLTIME`, `PARTTIME`, `CUSTOMERSUPPORT`, `HUMANRESOURCE` and `NOEXPERIENCEREQUIRED`.
- Added the job statuses `PENDING_REVIEW` and `REJECTED`.
- The tests use a local mock instead of the live API.
