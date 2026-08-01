# Unity Ads Demo (Kotlin)

تطبيق بسيط بصفحتين بيضاء مع زر تنقل، ويعرض الأنواع الثلاثة من إعلانات Unity Ads (Banner, Interstitial, Rewarded) باستخدام Game ID والـ Placements من لوحة التحكم مباشرة.

## رفع المشروع على GitHub وبناء الـ APK

1. أنشئ مستودع (repository) جديد فاضي على GitHub.
2. من مجلد المشروع على جهازك:
   ```bash
   git init
   git add .
   git commit -m "Unity Ads demo"
   git branch -M main
   git remote add origin https://github.com/USERNAME/REPO_NAME.git
   git push -u origin main
   ```
3. بمجرد الدفع (push)، GitHub Actions بيبدأ يبني التطبيق تلقائياً (تقدر تتابعه من تبويب **Actions** بالمستودع).
4. لما ينتهي البناء (يأخذ عادة 2-4 دقائق)، افتح الـ workflow run، وبتلاقي بالأسفل **Artifacts** → حمّل **app-debug-apk**.
5. فك الضغط عن الملف المضغوط تحصل على `app-debug.apk`، انقله لهاتفك وثبّته (فعّل "تثبيت من مصادر غير معروفة" إذا طلب منك).

## ملاحظة مهمة

الإعلانات مضبوطة على **وضع حقيقي (production)** مش test mode، متل ما طلبت. لا تضغط على الإعلانات بشكل متكرر من جهازك الشخصي قبل نشر التطبيق فعلياً على المتجر، لأن Unity ممكن يعتبر هذا نشاط احتيالي ويجمّد الحساب.
