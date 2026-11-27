FAIRNESS DATA ANALYZER — ANDROID PROJECT

এই ZIP-এ আছে:
- Android Studio / Gradle Android project
- Completed round record form
- Local SQLite database
- Server Seed, Client Seed, published hash সংরক্ষণ
- Exact input text-এর SHA-512 calculator
- Historical count, average, min, max
- CSV export
- GitHub Actions APK build workflow

সীমাবদ্ধতা:
- এটি কোনো গেমে সংযোগ করে না এবং অন্য অ্যাপের স্ক্রিন/ডেটা স্বয়ংক্রিয়ভাবে পড়ে না।
- এটি পরবর্তী রাউন্ডের ফল, জেতার Signal বা সম্ভাবনা অনুমান করে না।
- SHA-512 টুলটি শুধু ব্যবহারকারীর দেওয়া exact text hash করে; গেমের নিজস্ব অপ্রকাশিত seed formula অনুমান করে না।
- ডেটা এই ডিভাইসের SQLite-এ থাকে; ক্লাউডে নয়।
- APK এই পরিবেশে কম্পাইল করা যায়নি, কারণ Android SDK ও Gradle ইনস্টল নেই।

APK তৈরি:
পদ্ধতি ১: Android Studio-তে ZIP extract করে project open করুন। SDK install ও Gradle sync শেষে Build > Build APK(s) নির্বাচন করুন।
পদ্ধতি ২: GitHub-এ project push করুন। Actions tab থেকে “Build Android APK” workflow চালান। সফল হলে artifact থেকে app-debug.apk ডাউনলোড করুন।

প্রয়োজন: Android Studio compatible Gradle/Android plugin environment, JDK 17, Android SDK Platform 35.
