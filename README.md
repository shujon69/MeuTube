# MeuTube

বিজ্ঞাপন এড়িয়ে YouTube দেখার একটি ছোট Android অ্যাপ। অ্যাপটি ভেতরে YouTube-এর মোবাইল ওয়েবসাইট (`m.youtube.com`) দেখায়। এর জন্য কোনো API Key লাগে না।

## যা যা আছে
- বিজ্ঞাপন ব্লক ও স্কিপ
- SponsorBlock: sponsor ও intro অংশ স্কিপ
- Background play
- অ্যাপের ভেতরে ছোট popup player, যা সরানো যায়
- Picture-in-picture (Android 8.0 বা তার পরের ভার্সনে)
- নিজস্ব player: speed, quality, captions, fullscreen
- Sleep timer, Loop video, Hide Shorts, Picture-in-picture On/Off (Home screen-এর ⚙ বোতামে)

YouTube তাদের ওয়েবসাইট বদলালে কিছু feature কাজ করা বন্ধ করতে পারে।

## Install
1. এই repository-র **Releases** খুলুন।
2. সর্বশেষ release থেকে `MeuTube.apk` ডাউনলোড করুন।
3. ফাইলটি খুলে Install করুন। Android চাইলে "Install unknown apps" অনুমতি দিন।

Android 6.0 বা তার পরের ভার্সন লাগবে। "App not installed" দেখালে পুরোনো MeuTube uninstall করে আবার install করুন। এতে অ্যাপের ভেতরের login মুছে যাবে।

## Build
`main` branch-এ commit করলে GitHub Actions নিজে থেকে APK বানিয়ে Releases-এ প্রকাশ করে।

নিজের কম্পিউটারে (JDK 17, Android SDK 35, Gradle 8.9):

```bash
gradle :app:assembleDebug
```

APK পাবেন `app/build/outputs/apk/debug/` ফোল্ডারে।

## গুরুত্বপূর্ণ
- এটি YouTube বা Google-এর অফিসিয়াল অ্যাপ নয়।
- বিজ্ঞাপন এড়ানো YouTube-এর Terms of Service-এর বিরুদ্ধে। নিজ দায়িত্বে ব্যবহার করুন।
- UI-এর ধারণা [MeeTube](https://github.com/yashoncode/meetube) থেকে নেওয়া। এই প্রজেক্টের সাথে MeeTube-এর কোনো সম্পর্ক নেই।

## License
MIT License। বিস্তারিত `LICENSE` ফাইলে।
