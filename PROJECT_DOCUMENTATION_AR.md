# File Compression Utility

## فكرة المشروع وأهدافه

تطبيق Desktop يضغط ملف محلي إلى ZIP أو GZIP ويسترجع محتواه الأصلي. بند المشروع 18 في صفحة 6 يذكر ZIP وTAR وRAR كأمثلة للصيغ. التطبيق يستخدم ZIP وGZIP من مكتبة Java القياسية. صفحة 1 تطلب Singleton وFactory وثلاثة أنماط إضافية، وهي هنا Strategy وCommand وObserver.

## التقنيات والوظائف

Java 8+ وSwing وAnt في NetBeans. يستخدم `java.util.zip` و`java.io` و`java.nio.file` من مكتبات Java القياسية. الواجهة تختار المصدر والصيغة والوجهة وتعرض نتيجة الضغط أو فك الضغط.

## الكلاسات

| الكلاس | المسؤولية |
|---|---|
| Main | يفتح واجهة Swing على خيط أحداث الواجهة |
| MainFrame | يعرض الأزرار ويختار الملفات وينفذ الأوامر ويتلقى الحالة |
| CompressionManager | يتحقق من المسارات، وينسق التنفيذ، ويبلغ المراقبين. يستبدل الوجهة بعد اكتمال الملف المؤقت |
| FileHandler | يفتح ملفات الإدخال والإخراج وينقل البايتات بذاكرة مؤقتة صغيرة |
| CompressionFactory | ينشئ استراتيجية ZIP أو GZIP حسب الاختيار |
| FileTypeFactory | ينشئ معالجًا لكل فئة ويختار المعالج المناسب حسب امتداد الملف |
| FileTypeHandler | يوفّر التحقق المشترك من الامتداد وقابلية القراءة. المعالجات الثلاثة موجودة داخل `FileTypeFactory.java` |
| TextFileHandler | يحدد امتدادات النصوص TXT وCSV وMD |
| ImageFileHandler | يحدد امتدادات الصور JPG وJPEG وPNG وGIF |
| VideoFileHandler | يحدد امتدادات الفيديو MP4 وAVI وMKV |
| CompressionStrategy | يحدد عقد الضغط وفك الضغط |
| ZipStrategy | يكتب ZIP بعنصر واحد ويقرأ أول عنصر ملف |
| GzipStrategy | يكتب ويقرأ بيانات GZIP لملف واحد |
| Command | يحدد طريقة تشغيل العملية عبر `execute()` |
| CompressCommand | يخزن خيارات الضغط ويطلب تنفيذها من المدير |
| DecompressCommand | يخزن خيارات فك الضغط ويطلب تنفيذها من المدير |
| CompressionObserver | يحدد طريقة تلقي رسالة حالة العملية |

## الباترنز وعلاقتها بالكود

| الباترن | التطبيق والسبب |
|---|---|
| Singleton | المدير له نسخة واحدة تنسق العمليات وتمسك تسجيل المراقبين. معالج الملفات له نسخة واحدة تستخدمها الاستراتيجيتان لفتح الملفات ونقل البايتات |
| Factory | `CompressionFactory` يجمع قرار إنشاء استراتيجية الصيغة، و`FileTypeFactory` ينشئ معالجات الأنواع ويختار بينها باستخدام نفس قواعد التحقق لكل فئة |
| Strategy | المدير ينادي نفس الدوال لأي صيغة، وكل استراتيجية تعرف طريقة تنفيذ ZIP أو GZIP |
| Command | الزر ينشئ طلبًا بمدخلاته، و`execute()` يوجهه إلى الدالة المناسبة في المدير |
| Observer | الشاشة تسجّل نفسها عند المدير. المدير يبلغها من خلال الواجهة المشتركة، والشاشة تحدد طريقة عرض الرسالة |

## Class Diagram

```mermaid
classDiagram
    Main --> MainFrame
    MainFrame ..|> CompressionObserver
    MainFrame --> Command
    MainFrame --> CompressionManager
    Command <|.. CompressCommand
    Command <|.. DecompressCommand
    CompressCommand --> CompressionManager
    DecompressCommand --> CompressionManager
    CompressionManager --> CompressionObserver
    CompressionManager --> FileTypeFactory
    CompressionManager --> CompressionFactory
    CompressionManager --> CompressionStrategy
    FileTypeFactory ..> FileTypeHandler
    FileTypeHandler <|-- TextFileHandler
    FileTypeHandler <|-- ImageFileHandler
    FileTypeHandler <|-- VideoFileHandler
    CompressionFactory ..> CompressionStrategy
    CompressionStrategy <|.. ZipStrategy
    CompressionStrategy <|.. GzipStrategy
    ZipStrategy --> FileHandler
    GzipStrategy --> FileHandler
```

## مسار العملية

1. الشاشة تختار المصدر والوجهة والصيغة وتنفّذ الـCommand.
2. المدير يتحقق من المسارات. عند الضغط، يطلب معالج نوع الملف ويتحقق من الامتداد والقراءة.
3. مصنع الصيغ ينشئ الـStrategy. الاستراتيجية تفتح الملفات عن طريق `FileHandler`، وتنقل حتى 4096 بايت في المرة، وتغلق الـStreams تلقائيًا.
4. المدير ينقل الناتج المكتمل للوجهة، ويبلغ الشاشة بالنتيجة. فك الضغط يمر بنفس المسار مع تخطي تصنيف نوع المصدر.

## سيناريوهات الاختبار

| الاختبار | المتوقع |
|---|---|
| ضغط TXT إلى ZIP ثم فكّه | أرشيف بعنصر واحد وملف مسترجع مطابق بايت ببايت |
| ضغط TXT إلى GZIP ثم فكّه | ملف مسترجع مطابق بايت ببايت |
| اختيار PNG وMP4 | تصنيف Image وVideo في رسالة نجاح الضغط |
| ضغط EXE | رسالة رفض النوع |
| طلب صيغة خاطئة من CompressionFactory | رسالة Choose ZIP or GZIP |
| فك أرشيف تالف أو ZIP فارغ | رسالة فشل، والوجهة القديمة محفوظة |
| نفس مسار المصدر والوجهة | رفض العملية مع بقاء المصدر |
| اختيار وجهة موجودة | تظهر رسالة تأكيد قبل أي استبدال |

## الحدود

ملف واحد في كل عملية. فك ZIP يقرأ أول عنصر إذا كان ملفًا. نوع الملف بيتحدد بالامتداد وقابلية القراءة. تقليل الحجم يعتمد على محتوى الملف. استخدم ملفات صغيرة في العرض لأن التنفيذ بيتم أثناء انتظار الواجهة.

## نتائج التحقق

- نجح تجميع الكود باستخدام `javac --release 8` وبناء الـJAR باستخدام Ant المرفق مع NetBeans في مسار مؤقت.
- نجحت ست تجارب ضغط وفك ضغط عبر الـCommands من الـJAR على ملفات تجريبية بامتدادات TXT وPNG وMP4 باستخدام ZIP وGZIP. تطابق الناتج مع الأصل بايت ببايت، ووصل إشعار بكل نتيجة إلى الـObserver.
- نجح تصنيف الامتدادات العشرة المدعومة ورفض EXE وأرشيف ZIP تالف واستخدام المصدر كوجهة. ظل محتوى الوجهة الموجودة محفوظًا في اختبارات الرفض.
- تعذّر اختبار نافذة Swing في بيئة المراجعة بسبب عدم وصول Java إلى سطح مكتب Windows. خطوات تجربة الواجهة موجودة في `README_AR.md`.
