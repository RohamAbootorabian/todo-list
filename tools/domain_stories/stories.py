"""The Domain Stories of the to-do list, one per user story plus its alternative paths.

Every sentence reads:  actor --[n] verb--> work object --preposition--> other actor.
The notation has no symbol for a condition, so each alternative path is a story of
its own, told from start to end. Its id carries a letter: 04 is the main path of
user story 4 and 04a is an alternative to it.
"""

GUEST = {"icon": "Person", "lane": "L", "name": "مهمان"}
USER = {"icon": "Person", "lane": "L", "name": "کاربر"}
APP = {"icon": "System", "lane": "R", "name": "سامانهٔ کارها"}


def by_person(verb, obj, icon, prep="به"):
    return {"actor": "person", "verb": verb, "object": obj, "icon": icon,
            "prep": prep, "target": "app"}


def by_app(verb, obj, icon, prep=None):
    """An activity of the system; without a preposition it concerns no other actor."""
    return {"actor": "app", "verb": verb, "object": obj, "icon": icon,
            "prep": prep, "target": "person" if prep else None}


def story(sid, title, person, *sentences):
    return {"id": sid, "title": title, "sentences": list(sentences),
            "actors": {"person": person, "app": APP}}


STORIES = [
    story("01-register", "۱ — ثبت‌نام", GUEST,
          by_person("می‌دهد", "نام کاربری و رمز عبور", "Contact-Mail"),
          by_app("یکتا می‌یابد", "نام کاربری", "Contact-Mail"),
          by_app("هش می‌کند", "رمز عبور", "Security"),
          by_app("می‌سازد", "حساب کاربری", "Account-Tree", "برای")),
    story("01a-username-taken", "۱-الف — ثبت‌نام با نام کاربری تکراری", GUEST,
          by_person("می‌دهد", "نام کاربری و رمز عبور", "Contact-Mail"),
          by_app("پیدا می‌کند", "حساب دیگر با همین نام", "Account-Tree"),
          by_app("اعلام می‌کند", "تکراری بودن نام", "Info", "به")),
    story("01b-password-too-short", "۱-ب — ثبت‌نام با رمز عبور کوتاه", GUEST,
          by_person("می‌دهد", "رمز عبور ۵ نویسه‌ای", "Security"),
          by_app("رد می‌کند", "رمز عبور کوتاه", "Security"),
          by_app("یادآوری می‌کند", "حداقل ۸ نویسه", "Info", "به")),

    story("02-log-in", "۲ — ورود", GUEST,
          by_person("می‌دهد", "نام کاربری و رمز عبور", "Contact-Mail"),
          by_app("تطبیق می‌دهد", "رمز عبور با هش", "Security"),
          by_app("باز می‌کند", "نشست کاربر", "Dashboard", "برای")),
    story("02a-wrong-credentials", "۲-الف — ورود با اطلاعات نادرست", GUEST,
          by_person("می‌دهد", "رمز عبور نادرست", "Security"),
          by_app("رد می‌کند", "اطلاعات ورود", "Security"),
          by_app("نشان می‌دهد", "پیام خطای ورود", "Info", "به")),

    story("03-log-out", "۳ — خروج", USER,
          by_person("پایان می‌دهد", "نشست کاربر", "Dashboard", "در"),
          by_app("پاک می‌کند", "هویت کاربر جاری", "Account-Tree"),
          by_app("تأیید می‌کند", "خروج از حساب", "Info", "برای")),
    story("03a-use-after-log-out", "۳-الف — کار با فهرست‌ها پس از خروج", GUEST,
          by_person("می‌خواهد", "فهرست‌های کار", "View-List", "از"),
          by_app("نمی‌یابد", "نشست باز", "Dashboard"),
          by_app("نشان می‌دهد", "لزوم ورود دوباره", "Info", "به")),

    story("04-create-list", "۴ — ایجاد فهرست", USER,
          by_person("انتخاب می‌کند", "نام فهرست", "Pencil", "برای"),
          by_app("بررسی می‌کند", "نام فهرست", "Pencil"),
          by_app("می‌سازد", "فهرست خالی", "Folder", "برای")),
    story("04a-list-name-taken", "۴-الف — ایجاد فهرست با نام تکراری", USER,
          by_person("انتخاب می‌کند", "نام تکراری", "Pencil", "برای"),
          by_app("پیدا می‌کند", "فهرست هم‌نام کاربر", "Folder"),
          by_app("اعلام می‌کند", "تکراری بودن نام", "Info", "به")),

    story("05-view-lists", "۵ — مشاهدهٔ فهرست‌ها", USER,
          by_person("می‌خواهد", "فهرست‌های خودش", "View-List", "از"),
          by_app("می‌شمارد", "کارهای انجام‌نشده", "Assessment"),
          by_app("نشان می‌دهد", "فهرست‌ها با تعداد باقی‌مانده", "View-List", "به")),
    story("05a-no-lists", "۵-الف — کاربر بدون فهرست", USER,
          by_person("می‌خواهد", "فهرست‌های خودش", "View-List", "از"),
          by_app("نشان می‌دهد", "پیام نداشتن فهرست", "Info", "به")),

    story("06-delete-list", "۶ — حذف فهرست خالی", USER,
          by_person("انتخاب می‌کند", "فهرست خالی", "Folder", "در"),
          by_app("بررسی می‌کند", "کارهای فهرست", "View-List"),
          by_app("حذف می‌کند", "فهرست خالی", "Folder"),
          by_app("تأیید می‌کند", "حذف فهرست", "Info", "برای")),
    story("06a-list-not-empty", "۶-الف — حذف فهرستی که کار انجام‌شده دارد", USER,
          by_person("انتخاب می‌کند", "فهرست دارای کار", "Folder", "در"),
          by_app("پیدا می‌کند", "کار انجام‌شده", "Document"),
          by_app("نگه می‌دارد", "فهرست", "Folder"),
          by_app("توضیح می‌دهد", "دلیل رد حذف", "Info", "به")),

    story("07-add-task", "۷ — افزودن کار", USER,
          by_person("انتخاب می‌کند", "فهرست", "Folder", "در"),
          by_person("می‌دهد", "عنوان، اولویت و مهلت", "Pencil"),
          by_app("بررسی می‌کند", "عنوان و مهلت", "Calendar"),
          by_app("می‌افزاید", "کار انجام‌نشده", "Document", "برای")),
    story("07a-deadline-in-past", "۷-الف — افزودن کار با مهلت گذشته", USER,
          by_person("می‌دهد", "مهلت دیروز", "Calendar"),
          by_app("مقایسه می‌کند", "مهلت با تاریخ امروز", "Calendar"),
          by_app("نشان می‌دهد", "پیام مهلت نامعتبر", "Info", "به")),

    story("08-view-tasks", "۸ — مشاهدهٔ کارهای یک فهرست", USER,
          by_person("انتخاب می‌کند", "فهرست", "Folder", "در"),
          by_app("گرد می‌آورد", "کارهای فهرست", "View-List"),
          by_app("نشان می‌دهد", "جزئیات کارها", "Document", "به")),
    story("08a-empty-list", "۸-الف — مشاهدهٔ فهرست خالی", USER,
          by_person("انتخاب می‌کند", "فهرست خالی", "Folder", "در"),
          by_app("نشان می‌دهد", "پیام خالی بودن فهرست", "Info", "به")),

    story("09-edit-task", "۹ — ویرایش کار", USER,
          by_person("انتخاب می‌کند", "کار انجام‌نشده", "Document", "در"),
          by_person("می‌دهد", "مقادیر تازه", "Pencil"),
          by_app("بررسی می‌کند", "همهٔ مقادیر تازه", "Pencil"),
          by_app("ثبت می‌کند", "کار ویرایش‌شده", "Document", "برای")),
    story("09a-invalid-edit", "۹-الف — ویرایش با یک مقدار نامعتبر", USER,
          by_person("می‌دهد", "عنوان درست و مهلت گذشته", "Pencil"),
          by_app("رد می‌کند", "همهٔ تغییرات", "Pencil"),
          by_app("نگه می‌دارد", "کار با مقادیر قبلی", "Document"),
          by_app("نشان می‌دهد", "پیام مهلت نامعتبر", "Info", "به")),
    story("09b-edit-done-task", "۹-ب — ویرایش کار انجام‌شده", USER,
          by_person("انتخاب می‌کند", "کار انجام‌شده", "Document", "در"),
          by_app("رد می‌کند", "ویرایش", "Pencil"),
          by_app("توضیح می‌دهد", "دلیل رد ویرایش", "Info", "به")),

    story("10-change-status", "۱۰ — تغییر وضعیت کار", USER,
          by_person("علامت می‌زند", "کار انجام‌شده", "Document", "در"),
          by_app("ثبت می‌کند", "وضعیت تازه", "Thumb-up-down"),
          by_app("به‌روز می‌کند", "تعداد کارهای باقی‌مانده", "Assessment", "برای")),
    story("10a-same-status", "۱۰-الف — ثبت دوبارهٔ وضعیت فعلی", USER,
          by_person("دوباره علامت می‌زند", "کار انجام‌شده", "Document", "در"),
          by_app("رد می‌کند", "وضعیت تکراری", "Thumb-up-down"),
          by_app("اعلام می‌کند", "وضعیت فعلی کار", "Info", "به")),

    story("11-delete-task", "۱۱ — حذف کار", USER,
          by_person("انتخاب می‌کند", "کار", "Document", "در"),
          by_app("می‌پرسد", "اطمینان از حذف", "Conversation", "از"),
          by_person("تأیید می‌کند", "حذف کار", "Thumb-up-down", "برای"),
          by_app("حذف می‌کند", "کار", "Document", "برای")),
    story("11a-deletion-cancelled", "۱۱-الف — انصراف از حذف کار", USER,
          by_person("انتخاب می‌کند", "کار", "Document", "در"),
          by_app("می‌پرسد", "اطمینان از حذف", "Conversation", "از"),
          by_person("پس می‌گیرد", "درخواست حذف", "Thumb-up-down", "از"),
          by_app("نگه می‌دارد", "کار", "Document", "برای")),

    story("12-view-overdue", "۱۲ — مشاهدهٔ کارهای عقب‌افتاده", USER,
          by_person("می‌خواهد", "کارهای عقب‌افتاده", "Time", "از"),
          by_app("جدا می‌کند", "کارهای انجام‌نشدهٔ مهلت‌گذشته", "Calendar"),
          by_app("مرتب می‌کند", "کارها بر پایهٔ مهلت", "View-List"),
          by_app("نشان می‌دهد", "کارها با نام فهرست", "Time", "به")),
    story("12a-nothing-overdue", "۱۲-الف — نبود کار عقب‌افتاده", USER,
          by_person("می‌خواهد", "کارهای عقب‌افتاده", "Time", "از"),
          by_app("نشان می‌دهد", "پیام نبود کار عقب‌افتاده", "Info", "به")),

    story("13-not-your-item", "محدودیت مشترک ۴ تا ۱۲ — شناسهٔ متعلق به فرد دیگر", USER,
          by_person("می‌دهد", "شناسهٔ فهرست فرد دیگر", "Folder"),
          by_app("مقایسه می‌کند", "مالک فهرست با کاربر", "Account-Tree"),
          by_app("نشان می‌دهد", "پیام «مورد یافت نشد»", "Info", "به")),

    story("14-view-unfinished", "قابلیت افزوده — مشاهدهٔ همهٔ کارهای انجام‌نشده", USER,
          by_person("می‌خواهد", "همهٔ کارهای انجام‌نشده", "View-List", "از"),
          by_app("گرد می‌آورد", "کارهای انجام‌نشدهٔ همهٔ فهرست‌ها", "Assessment"),
          by_app("مرتب می‌کند", "کارها بر پایهٔ مهلت", "Calendar"),
          by_app("نشان می‌دهد", "کارها با نام فهرست", "View-List", "به")),
]
