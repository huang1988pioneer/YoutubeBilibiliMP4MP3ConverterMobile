#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
: "${ANDROID_HOME:?請設定 Android SDK 路徑}"
tools="$ANDROID_HOME/build-tools/35.0.0"
repo=huang1988pioneer/YoutubeBilibiliMP4MP3ConverterMobile
if [[ $(git branch --show-current) != main || -n $(git status --porcelain) ]]; then
    echo "請先在 main 完成提交並保持工作區乾淨" >&2
    exit 1
fi
commit=$(git rev-parse HEAD)
version=$(awk '/^ +versionName = / {gsub(/"/,"",$3); print $3}' app/build.gradle.kts)
[[ $version =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]]
tag=v$version
latest=$(gh release view -R "$repo" --json tagName -q .tagName)
[[ $(printf '%s\n' "$latest" "$tag" | sort -V | tail -1) == "$tag" && $latest != "$tag" ]] || {
    echo "版本必須高於 $latest" >&2
    exit 1
}
[[ -z $(git ls-remote origin "refs/tags/$tag") ]] || exit 1
./gradlew :app:testDebugUnitTest :app:assembleRelease
apk=app/build/outputs/apk/release/app-release.apk
cert=$("$tools/apksigner" verify --print-certs "$apk" | awk '/certificate SHA-256 digest/ {print $NF}')
# v1.6.0 公開簽章憑證
[[ $cert == f588a739e9b0dc8c0470ea232e89495eec21e4bd16e4bd1f29a2fca333aa36ef ]]
package=$("$tools/aapt" dump badging "$apk" | grep '^package:')
[[ $package == "package: name='com.huang1988pioneer.mediaconverter.preview' "* && $package == *"versionName='$version'"* ]]
asset="app/build/outputs/apk/release/YoutubeBilibiliMP4MP3Converter-$tag-android.apk"
cp "$apk" "$asset"
[[ $(git rev-parse HEAD) == "$commit" && -z $(git status --porcelain) ]]
git push origin "$commit:refs/heads/main"
gh release create "$tag" "$asset" -R "$repo" --target "$commit" --title "影音轉換大師 Android $tag" --notes "${1:-$(git log -1 --format=%s)}"

# Only report the download link after GitHub confirms the uploaded APK matches.
digest=$(shasum -a 256 "$asset" | awk '{print "sha256:" $1}')
url=$(gh release view "$tag" -R "$repo" --json isDraft,assets --jq \
    "select(.isDraft == false) | .assets[] | select(.name == \"${asset##*/}\" and .state == \"uploaded\" and .digest == \"$digest\") | .url")
if [[ -z "$url" ]]; then
    echo "已建立 $tag，但無法核對公開 APK 的 SHA-256。請檢查 GitHub Release。" >&2
    exit 1
fi
printf 'APK %s\n%s\n' "$url" "$digest"
