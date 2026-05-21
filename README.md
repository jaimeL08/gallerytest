# 📱 GalleryApp

Android 10〜14対応のギャラリーアプリ。  
GitHubにプッシュするだけで **GitHub Actions が自動でAPKをビルド** → スマホで直接ダウンロード&インストールできます。

---

## 🚀 セットアップ（初回のみ・5分）

### Step 1 — リポジトリを作る

```bash
# GitHubでリポジトリを新規作成してから:
git init
git remote add origin https://github.com/YOUR_NAME/GalleryApp.git
git add .
git commit -m "Initial commit"
git push -u origin main
```

プッシュした瞬間に GitHub Actions が起動し、Debug APKが自動でビルドされます。

---

### Step 2 — スマホにダウンロード

**Debug APK（pushのたびに自動生成）**

1. GitHubリポジトリを開く
2. **Actions タブ** → 最新のワークフロー実行をタップ
3. 下の **Artifacts** セクションに `GalleryApp-debug-xxxxxxx.apk` が表示される
4. タップしてダウンロード → インストール

> ⚠️ Artifactのダウンロードには **GitHubログイン**が必要です（無料アカウントでOK）

---

### Step 3 — リリースAPK（ログイン不要でダウンロード可能）

タグをプッシュすると **GitHub Release** が自動作成され、**誰でもログインなしでAPKをダウンロード**できます。

```bash
git tag v1.0.0
git push origin v1.0.0
```

→ リポジトリの **Releases** ページにAPKが公開されます。  
→ スマホのブラウザで直接アクセスしてダウンロード可能。

---

## 🔑 本番署名の設定（任意）

署名なしでも動作しますが、本番配布には独自キーストアを推奨します。

### キーストアを作成（ローカルで1回だけ）

```bash
keytool -genkey -v \
  -keystore keystore/release.jks \
  -keyalg RSA -keysize 2048 \
  -validity 10000 \
  -alias gallery \
  -storepass YOUR_STORE_PASS \
  -keypass YOUR_KEY_PASS \
  -dname "CN=Your Name,O=Your Org,C=JP"
```

### GitHubにSecretとして登録

GitHubリポジトリ → **Settings > Secrets and variables > Actions > New repository secret**

| Secret名 | 値 |
|---|---|
| `KEYSTORE_BASE64` | `base64 keystore/release.jks` の出力 |
| `KEYSTORE_PASSWORD` | ストアパスワード |
| `KEY_ALIAS` | `gallery` |
| `KEY_PASSWORD` | キーパスワード |

```bash
# base64変換コマンド（macOS）
base64 -i keystore/release.jks | pbcopy

# Linux
base64 keystore/release.jks
```

> ✅ Secretが未設定でもビルドは成功します（デバッグキーで署名されます）

---

## 📦 生成されるAPKの種類

| ファイル名 | 対象 | 推奨 |
|---|---|:---:|
| `*-universal-release.apk` | すべての端末 | ✅ |
| `*-arm64-v8a-release.apk` | 最新Android（64bit） | |
| `*-armeabi-v7a-release.apk` | 旧Android（32bit） | |
| `*-x86_64-release.apk` | エミュレータ | |

---

## ⚙️ ワークフロー動作まとめ

```
git push main     →  Debug APK ビルド → Actions > Artifacts に30日保存
git push v1.0.0   →  Release APK ビルド → GitHub Releases に永久公開
手動実行          →  Actions タブ > Run workflow でビルドタイプ選択可
```

---

## 🛠️ ローカルビルド（Android Studio不要）

```bash
# 前提: ANDROID_HOME が設定されていること
export ANDROID_HOME=$HOME/Android/Sdk   # Linux/macOS

./build_apk.sh debug    # → app/build/outputs/apk/debug/
./build_apk.sh release  # → app/build/outputs/apk/release/
```
