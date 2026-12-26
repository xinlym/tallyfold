# TallyFold · HarmonyOS pilot / 鸿蒙试点

This single-entry Stage phone pilot covers list comparison only. Use this directory as the project root with DevEco Command Line Tools 6.1.1.300 (model 6.1.1, target 6.1.1(24), compatible 6.0.0(20)).

Enter one unit per line and tap **Compare**. Each list accepts 50,000 UTF-16 code units. Edits invalidate results. Totals cover all units, with the first 20 distinct names shown per difference list. English is the fallback. Simplified Chinese, Traditional Chinese and Japanese follow the system language.

手机单 entry Stage 工程，以本目录为工程根目录。工具链版本见上文。本试点仅覆盖清单核对。

每行一件，重复输入可累加数量，点击 **核对** 查看差异。每侧上限为 50,000 个 UTF-16 代码单元，编辑后需重新核对。统计包含全部物品，缺少和多收各显示前 20 个不同名称。默认英文，简中、繁中和日语跟随系统。

## GitHub Actions / 云端打包

The [workflow](../.github/workflows/harmonyos.yml) runs only in public `xinlym/tallyfold`, manually or on pushes to `ci/harmonyos-pilot` that change `harmonyos/**` or the workflow itself. This isolated trial uses read-only repository access, no user secrets and no signing credentials. The tools come from the third-party `isaced/setup-ohos` GitHub mirror, not a Huawei download URL. CI checks the GitHub-provided SHA-256 before extraction.

After Node tests, CI builds unsigned debug packages. It checks ZIP CRCs, the standalone HAP and the single HAP inside the App Pack for Ark bytecode, bundle ID, entry module and absence of requested permissions. Only the HAP, App Pack and `SHA256SUMS` are retained for one day. See the latest CI run for build and package verification results. The app has not been tested on a physical device.

仅在公开仓库 `xinlym/tallyfold` 手动触发，或向 `ci/harmonyos-pilot` 推送涉及 `harmonyos/**` 或工作流自身的改动时触发。隔离试验只读仓库，不传入用户密钥或签名凭据。工具链取自第三方 GitHub 镜像 `isaced/setup-ohos`，并非华为官方直链。解压前按 GitHub 提供的 SHA-256 校验。

CI 先跑 Node 测试，再构建未签名调试包。检查 ZIP CRC，并核验独立 HAP 与 App Pack 内唯一 HAP 的 Ark 字节码、包名、entry 模块及无请求权限。仅保留 HAP、App Pack 和 `SHA256SUMS` 一天。构建和包验收结果以最新 CI 记录为准。尚未进行真机测试。

Run the logic tests from the repository root with Node 22.23.4 / 在仓库根目录直接测试应用使用的 Slip.ts。

```sh
node --experimental-strip-types --test harmonyos/tests/slip.test.mjs
```
