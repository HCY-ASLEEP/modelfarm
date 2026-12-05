# 发布 Debug APK

GitHub Actions 在 GitHub Release 发布时自动构建 Android Debug APK，并上传到该 Release 的 Assets。正式版和预发布版均会触发；普通提交、PR、单独推送 tag、保存 Release 草稿均不会触发。

## 发布步骤

1. 将 `.github/workflows/release-debug.yml` 和项目代码提交并推送到 GitHub。
2. 如需更新应用内版本，先修改 `app/build.gradle.kts` 中的 `versionName` 和 `versionCode`，提交并推送。Release tag 不会自动修改应用版本。
3. 在 GitHub 仓库进入 **Releases → Draft a new release**，选择要发布的提交并创建版本 tag（例如 `v1.4`）。选中的提交需要包含工作流文件。
4. 点击 **Publish release**，在 **Actions → Build Debug APK for Release** 查看构建进度。
5. 构建成功后，从该 Release 的 **Assets** 下载 `modelfarm-debug.apk`。Actions 运行页面也会保存一份构建产物，保留 30 天。

流程使用 GitHub 自动提供的 `GITHUB_TOKEN` 上传附件，无需添加密钥。仓库或组织策略需允许工作流的 `contents: write` 权限。构建失败后，可在 Actions 中重新运行该任务；成功后会覆盖同名 APK 附件。

APK 使用 Android 默认 Debug 签名。GitHub 托管 runner 的临时环境可能在不同构建间生成不同签名，因此跨版本覆盖安装可能需要先卸载旧应用。
