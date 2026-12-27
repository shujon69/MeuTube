# MyTube — Android Video App

এটি একটি ছোট Android ভিডিও অ্যাপ। এতে আছে:
- YouTube ভিডিও Search
- ভিডিও Thumbnail, Title ও Channel Name
- ভিডিওতে চাপ দিলে অ্যাপের ভেতরে Player
- Dark Home Screen
- GitHub Actions দিয়ে APK Build এবং Releases-এ প্রকাশ

## গুরুত্বপূর্ণ
- Search ও Thumbnail চালু করতে YouTube Data API v3 Key লাগবে।
- API Key না দিলে অ্যাপ Build হবে, কিন্তু Live Search/Thumbnail কাজ করবে না।
- YouTube-এর বিজ্ঞাপন বন্ধ বা এড়িয়ে যাওয়ার ব্যবস্থা নেই।
- ভিডিওর মালিক Embedded Playback বন্ধ রাখলে সেই ভিডিও অ্যাপের ভেতরে চলবে না।
- এটি YouTube/Google-এর অফিসিয়াল অ্যাপ নয়।

## ধাপ ১ — Google থেকে API Key নিন (একবারই করতে হবে)
1. https://console.cloud.google.com/ খুলুন।
2. Google Account দিয়ে Sign in করুন এবং একটি Project তৈরি করুন।
3. **APIs & Services → Library** খুলে **YouTube Data API v3** খুঁজে Enable করুন।
4. **APIs & Services → Credentials → Create credentials → API key** চাপুন।
5. API Key কপি করে রাখুন। এটি কাউকে পাঠাবেন না।

## ধাপ ২ — API Key GitHub-এ Secret হিসেবে রাখুন
1. আপনার GitHub Repository খুলুন।
2. **Settings → Secrets and variables → Actions** খুলুন।
3. **New repository secret** চাপুন।
4. Name লিখুন: `YOUTUBE_API_KEY`
5. Secret-এর Value ঘরে Google থেকে পাওয়া API Key Paste করুন।
6. **Add secret** চাপুন।

API Key APK-এর ভেতরে থাকায় দক্ষ কেউ সেটি বের করতে পারে। Google Cloud-এ YouTube Data API v3-এ সীমাবদ্ধ করুন এবং Quota নজরে রাখুন।

## ধাপ ৩ — GitHub-এ Project Upload করুন
1. এই ZIP Extract করুন।
2. Extract করা `MyTube-Full-App` Folder খুলুন।
3. ভেতরের সব ফাইল ও Folder Repository-র মূল জায়গায় Upload করুন — ZIP-টি একক ফাইল হিসেবে Upload করবেন না।
4. `.github` নামের Folder-টিও Upload করতে হবে; এর ভেতরে APK Build করার Workflow আছে।
5. একই নামে ফাইল থাকলে Replace করুন এবং Commit Changes দিন।

## ধাপ ৪ — APK নিন
1. Repository-র **Actions** Tab খুলুন।
2. **Build MyTube APK** Workflow শেষ হওয়া পর্যন্ত অপেক্ষা করুন।
3. Build সফল হলে Repository-র **Releases** খুলুন।
4. সর্বশেষ Release থেকে `app-debug.apk` Download করুন।
5. APK Android ফোনে নিয়ে Install করুন। Android চাইলে ওই Browser/File Manager থেকে Install করার অনুমতি দিন।

## লাইসেন্স
এই প্রজেক্টের নিজস্ব Starter Code MIT License-এর অধীনে।
