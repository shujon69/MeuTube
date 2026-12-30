# MeuTube

বিজ্ঞাপন ছাড়া YouTube ভিডিও আর গান, একই Android অ্যাপে।

MeuTube হলো [MeeTube](https://github.com/yashoncode/meetube) (yashoncode ও contributor-দের তৈরি)-এর একটি fork। অ্যাপের ভেতরে এখনো MeeTube নাম ও icon দেখা যেতে পারে।

## Features
- বিজ্ঞাপন ছাড়া ভিডিও, SponsorBlock ও dislike সংখ্যা
- Screen বন্ধ রেখেও চালু থাকে, mini player ও Picture-in-picture
- MeeTune (beta): গান, synced lyrics, karaoke, mix ও library
- Download করে offline-এ দেখা ও শোনা
- Equalizer, sleep timer, playback speed
- Channel, community post ও live chat
- Liquid glass UI অথবা YouTube mode
- Android Auto

পুরো তালিকা: [FEATURES.md](FEATURES.md)

## Download
[Releases](https://github.com/shujon69/MeuTube/releases) থেকে APK নামান। সেখানে `.apk` ফাইল না থাকলে build এখনো প্রকাশ হয়নি।

| আপনার ফোন | কোন APK |
| :-- | :-- |
| বেশিরভাগ ফোন | `arm64-v8a` |
| পুরোনো বা 32-bit ফোন | `armeabi-v7a` |
| নিশ্চিত না হলে | `universal` |

Android 7.0 বা তার পরের ভার্সন লাগবে।

Install-এর সময় Play Protect সতর্ক করতে পারে, কারণ এটি Play Store-এর অ্যাপ নয়। শুধু এই repository থেকে নামানো APK install করুন, এবং নিজের বিবেচনায় সিদ্ধান্ত নিন।

আসল MeeTube আগে থেকে install থাকলে signing key আলাদা হওয়ায় install ব্যর্থ হবে। তখন সেটি uninstall করতে হবে।

## Build
Source থেকে build করার নিয়ম: [docs/BUILDING.md](docs/BUILDING.md)

```bash
git clone --recursive https://github.com/shujon69/MeuTube
cd MeuTube
./gradlew :mobile:assembleStmobileDebug
```

## Privacy
[PRIVACY.md](PRIVACY.md) দেখুন। এটি মূল MeeTube-এর নীতি।

## Credits
- [MeeTube](https://github.com/yashoncode/meetube)
- [SmartTube](https://github.com/yuliskov/SmartTube)
- অন্যান্য: [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)

## License
[GPL-3.0](LICENSE)। মূল কাজের স্বত্ব তার নির্মাতাদের।

## দ্রষ্টব্য
এটি YouTube বা Google-এর অফিসিয়াল অ্যাপ নয়। বিজ্ঞাপন এড়ানো বা ডাউনলোড করা YouTube-এর Terms of Service-এর বিরুদ্ধে হতে পারে। নিজ দায়িত্বে ব্যবহার করুন।
