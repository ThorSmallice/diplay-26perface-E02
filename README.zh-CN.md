# DiPlay — 吉利星瑞 E02 适配版

DiPlay 是运行在 Android 车机上的独立 CarPlay 接收端。本分支面向吉利星瑞 E02 / Flyme Auto，保留当前本地项目已有的星瑞车标、车型名称和连接方式，基于上游 [DiPlay](https://github.com/shihabal3amri/DiPlay) 与 [xcertplay](https://github.com/shilapi/xcertplay) 项目。

## 功能

- USB 有线 CarPlay，以及 Wi-Fi Direct、车机热点、同一局域网等无线连接方式；实际可用性取决于车机的 Android 和 Wi-Fi 实现。
- CarPlay 媒体、导航、麦克风及通话音频链路。
- 在厂商接口兼容时提供方向盘控制、仪表显示和车机生命周期等可选集成。
- 继承 DiPlay 的多语言、诊断和显示控制功能。

当前目标车机为 Android 9 / API 28。本分支仍在适配中；上游已有功能和自动化构建结果不能证明它们已在该车机上全部正常工作。已知兼容性和设备证据见[兼容说明](docs/COMPATIBILITY.md)及发布说明。普通源码构建不含 CarPlay 运行时认证材料，因此不能单独连接 iPhone。

## 技术栈

Kotlin、Java、C/C++、Jetpack Compose、AndroidX 和 Gradle。应用最低支持 Android 7.0（API 24），原生组件使用 Android NDK 构建。

## 安装与构建

将 `mobile` 应用安装到 Android 车机，而非 iPhone。若要覆盖更新已有安装，应用 ID 和 Android 签名证书必须一致。正式版应用 ID 为 `com.shihab.diplay`。

安装 JDK 25、Android SDK Platform 37、Build Tools 36.0.0 和 NDK 28.2.13676358 后，可构建不含运行时认证材料的调试包：

```sh
./gradlew :mobile:assembleDebug
```

Windows 使用 `gradlew.bat :mobile:assembleDebug`。APK 输出在 `mobile/build/outputs/apk/debug/mobile-debug.apk`。完整源码检查命令：

```sh
./gradlew :shared:testDebugUnitTest :common:testDebugUnitTest :home:testDebugUnitTest \
  :mobile:lintDebug :automotive:lintDebug :home:lintDebug :maphost:lintDebug \
  :mobile:assembleDebug :automotive:assembleDebug :home:assembleDebug :maphost:assembleDebug
```

Android Studio、独立车机测试包和正式签名构建说明见[构建指南](docs/BUILD.md)。签名密钥和运行时认证材料通过 GitHub Actions 仓库 Secrets 提供；源码构建不会取得这些材料。公开 standalone beta APK 会包含可提取的独立授权运行时身份。所需密钥及检查见 [Android 验证流水线](.github/workflows/android.yml)和 [Beta 发布流水线](.github/workflows/release.yml)。

## 许可证

DiPlay E02 组合项目采用 GNU Affero General Public License 3.0（AGPL-3.0-only），完整文本见 [LICENSE](LICENSE)。上游声明、独立授权的代码、图片和运行时认证材料见[第三方声明](docs/THIRD_PARTY_NOTICES.md)；项目主许可证不会覆盖这些单独列出的材料。
