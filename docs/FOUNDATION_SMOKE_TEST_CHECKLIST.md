# Foundation Smoke Test Checklist

## GitHub CI
- [ ] Private repository created
- [ ] ZIP contents extracted into repository root (not nested under an extra folder)
- [ ] `.github/workflows/android-ci.yml` is present
- [ ] Actions enabled
- [ ] `Android CI - Foundation Preview` run on `main`
- [ ] Unit tests pass
- [ ] Lint passes
- [ ] Debug APK builds
- [ ] APK signature verification passes
- [ ] APK artifact downloaded and extracted

## Android phone
- [ ] Install debug APK on test device
- [ ] Launch in airplane mode
- [ ] Open all five navigation tabs
- [ ] Change theme and font scale; Apply
- [ ] Close and reopen app; confirm preferences persist
- [ ] Check RTL layout and text clipping
- [ ] Confirm no real user data is entered into this disposable preview

## Owner decisions required before persistent data
- [ ] Permanent applicationId
- [ ] Minimum supported Android API
- [ ] Current target/compile SDK
- [ ] Owner-controlled stable signing key and offline backup
- [ ] Database and backup encryption policy
- [ ] Android system backup / device transfer policy

Do not begin Task CRUD / Room until the CI and device smoke test pass and blocking owner decisions are confirmed.
