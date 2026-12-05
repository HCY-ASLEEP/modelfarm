# 发布 Debug APK

GitHub Actions 在推送任意 tag 时自动构建 Android Debug APK，并上传到对应 GitHub Release 的 Assets。Release 不存在时自动创建。普通分支 push、PR 和手动发布 Release 不会触发。

## 发布步骤

1. 将 `.github/workflows/release-debug.yml` 和项目代码提交并推送到 GitHub。
2. 如需更新应用内版本，先修改 `app/build.gradle.kts` 中的 `versionName` 和 `versionCode`，提交并推送。tag 不会自动修改应用版本。
3. 在包含最新工作流的提交上创建并推送新版本 tag，例如下方的 `1.0.1`。
4. 在 **Actions → Build Debug APK for Release** 查看构建进度，无需手动创建 Release。
5. 构建成功后，从该 Release 的 **Assets** 下载 `modelfarm-debug.apk`。Actions 运行页面也会保存一份构建产物，保留 30 天。

```bash
git tag 1.0.1
git push origin 1.0.1
```

流程使用 GitHub 自动提供的 `GITHUB_TOKEN` 创建 Release 和上传附件，无需添加密钥。仓库或组织策略需允许工作流的 `contents: write` 权限。构建失败后，可在 Actions 中重新运行该任务；成功后会覆盖同名 APK 附件。已存在的 tag 不会因为更新工作流而自动重新触发，也不会自动指向新提交；后续发布请使用新版本 tag。

APK 使用 Android 默认 Debug 签名。GitHub 托管 runner 的临时环境可能在不同构建间生成不同签名，因此跨版本覆盖安装可能需要先卸载旧应用。
