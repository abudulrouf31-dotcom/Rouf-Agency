package com.example.data

import java.util.Calendar

data class Hadith(
    val englishText: String,
    val urduText: String,
    val narratorEnglish: String,
    val narratorUrdu: String,
    val sourceEnglish: String,
    val sourceUrdu: String,
    val topicEnglish: String,
    val topicUrdu: String
)

object HadithProvider {
    val offlineHadiths = listOf(
        Hadith(
            englishText = "Actions are judged by intentions, and every person will get what he intended.",
            urduText = "اعمال کا دارومدار نیتوں پر ہے، اور ہر انسان کو وہی ملے گا جس کی اس نے نیت کی۔",
            narratorEnglish = "Narrated by Umar bin Al-Khattab (RA)",
            narratorUrdu = "روایت ہے حضرت عمر بن الخطاب رضی اللہ عنہ سے",
            sourceEnglish = "Sahih al-Bukhari 1",
            sourceUrdu = "صحیح بخاری: حدیث نمبر ۱",
            topicEnglish = "Sincerity (Ikhlas)",
            topicUrdu = "اخلاصِ نیت"
        ),
        Hadith(
            englishText = "None of you truly believes until he loves for his brother what he loves for himself.",
            urduText = "تم میں سے کوئی اس وقت تک (کامل) مومن نہیں ہوسکتا جب تک وہ اپنے بھائی کے لیے بھی وہی پسند نہ کرے جو اپنے لیے پسند کرتا ہے۔",
            narratorEnglish = "Narrated by Anas bin Malik (RA)",
            narratorUrdu = "روایت ہے حضرت انس بن مالک رضی اللہ عنہ سے",
            sourceEnglish = "Sahih al-Bukhari 13",
            sourceUrdu = "صحیح بخاری: حدیث نمبر ۱۳",
            topicEnglish = "Brotherhood & Love",
            topicUrdu = "اخوت اور محبت"
        ),
        Hadith(
            englishText = "The best among you are those who have the best manners and character.",
            urduText = "تم میں سے بہترین لوگ وہ ہیں جن کے اخلاق سب سے اچھے ہیں۔",
            narratorEnglish = "Narrated by Abdullah bin Amr (RA)",
            narratorUrdu = "روایت ہے حضرت عبداللہ بن عمرو رضی اللہ عنہ سے",
            sourceEnglish = "Sahih al-Bukhari 3559",
            sourceUrdu = "صحیح بخاری: حدیث نمبر ۳۵۵۹",
            topicEnglish = "Good Character",
            topicUrdu = "حسنِ اخلاق"
        ),
        Hadith(
            englishText = "Your smiling in the face of your brother is charity (Sadaqah).",
            urduText = "اپنے بھائی کے چہرے پر تمہارا مسکرانا بھی تمہارے لیے صدقہ ہے۔",
            narratorEnglish = "Narrated by Abu Dharr (RA)",
            narratorUrdu = "روایت ہے حضرت ابو ذر رضی اللہ عنہ سے",
            sourceEnglish = "Jami` at-Tirmidhi 1956",
            sourceUrdu = "جامع ترمذی: حدیث نمبر ۱۹۵۶",
            topicEnglish = "Smile & Charity",
            topicUrdu = "تبسم اور صدقہ"
        ),
        Hadith(
            englishText = "Allah does not look at your appearance or your wealth, but He looks at your hearts and your deeds.",
            urduText = "اللہ تعالیٰ تمہاری شکلوں اور تمہارے مالوں کو نہیں دیکھتا، بلکہ وہ تمہارے دلوں اور تمہارے اعمال کو دیکھتا ہے۔",
            narratorEnglish = "Narrated by Abu Hurairah (RA)",
            narratorUrdu = "روایت ہے حضرت ابو ہریرہ رضی اللہ عنہ سے",
            sourceEnglish = "Sahih Muslim 2564",
            sourceUrdu = "صحیح مسلم: حدیث نمبر ۲۵۶۴",
            topicEnglish = "What Allah Judges",
            topicUrdu = "دلوں اور نیتوں کا تقویٰ"
        ),
        Hadith(
            englishText = "A good word is a charity.",
            urduText = "ہر اچھی اور پاکیزہ بات کہنا بھی صدقہ ہے۔",
            narratorEnglish = "Narrated by Abu Hurairah (RA)",
            narratorUrdu = "روایت ہے حضرت ابو ہریرہ رضی اللہ عنہ سے",
            sourceEnglish = "Sahih al-Bukhari 2989",
            sourceUrdu = "صحیح بخاری: حدیث نمبر ۲۹۸۹",
            topicEnglish = "Speech & Charity",
            topicUrdu = "نیک کلامی"
        ),
        Hadith(
            englishText = "He who believes in Allah and the Last Day should speak good or remain silent.",
            urduText = "جو شخص اللہ اور آخرت کے دن پر ایمان رکھتا ہو اسے چاہیے کہ وہ بھلی بات کہے یا پھر خاموش رہے۔",
            narratorEnglish = "Narrated by Abu Hurairah (RA)",
            narratorUrdu = "روایت ہے حضرت ابو ہریرہ رضی اللہ عنہ سے",
            sourceEnglish = "Sahih al-Bukhari 6018",
            sourceUrdu = "صحیح بخاری: حدیث نمبر ۶۰۱۸",
            topicEnglish = "Guard Your Tongue",
            topicUrdu = "زبان کی حفاظت"
        ),
        Hadith(
            englishText = "The best of you are those who learn the Quran and teach it to others.",
            urduText = "تم میں سے بہترین شخص وہ ہے جو قرآن مجید سیکھے اور دوسروں کو سکھائے۔",
            narratorEnglish = "Narrated by Uthman bin Affan (RA)",
            narratorUrdu = "روایت ہے حضرت عثمان بن عفان رضی اللہ عنہ سے",
            sourceEnglish = "Sahih al-Bukhari 5027",
            sourceUrdu = "صحیح بخاری: حدیث نمبر ۵۰۲۷",
            topicEnglish = "Quran & Knowledge",
            topicUrdu = "قرآن اور علمِ دین"
        ),
        Hadith(
            englishText = "Cleanliness and purity are half of faith.",
            urduText = "پاکیزگی اور طہارت آدھا ایمان ہے۔",
            narratorEnglish = "Narrated by Abu Malik al-Ash'ari (RA)",
            narratorUrdu = "روایت ہے حضرت ابو مالک اشعری رضی اللہ عنہ سے",
            sourceEnglish = "Sahih Muslim 223",
            sourceUrdu = "صحیح مسلم: حدیث نمبر ۲۲۳",
            topicEnglish = "Purity (Taharah)",
            topicUrdu = "پاکیزگی اور صفائی"
        ),
        Hadith(
            englishText = "He who does not show mercy to our young ones and respect our elders is not one of us.",
            urduText = "وہ ہم میں سے نہیں ہے جو ہمارے چھوٹوں پر رحم نہیں کرتا اور ہمارے بڑوں کے حق کی پہچان (عزت) نہیں کرتا۔",
            narratorEnglish = "Narrated by Anas bin Malik (RA)",
            narratorUrdu = "روایت ہے حضرت انس بن مالک رضی اللہ عنہ سے",
            sourceEnglish = "Jami` at-Tirmidhi 1919",
            sourceUrdu = "جامع ترمذی: حدیث نمبر ۱۹۱۹",
            topicEnglish = "Compassion & Respect",
            topicUrdu = "رحم دلی اور احترام"
        ),
        Hadith(
            englishText = "Allah is gentle and He loves gentleness in all matters.",
            urduText = "بیشک اللہ تعالیٰ نرم مزاج ہے اور ہر معاملے میں نرمی کو پسند فرماتا ہے۔",
            narratorEnglish = "Narrated by Aisha (RA)",
            narratorUrdu = "روایت ہے ام المؤمنین حضرت عائشہ رضی اللہ عنہا سے",
            sourceEnglish = "Sahih al-Bukhari 6927",
            sourceUrdu = "صحیح بخاری: حدیث نمبر ۶۹۲۷",
            topicEnglish = "Gentleness (Rifq)",
            topicUrdu = "نرمی اور شفقت"
        ),
        Hadith(
            englishText = "The upper hand is better than the lower hand (the one who gives is better than the one who takes).",
            urduText = "اوپر والا ہاتھ نیچے والے ہاتھ سے بہتر ہے (یعنی دینے والا ہاتھ لینے والے ہاتھ سے بہتر ہے)۔",
            narratorEnglish = "Narrated by Hakim bin Hazam (RA)",
            narratorUrdu = "روایت ہے حضرت حکیم بن حزام رضی اللہ عنہ سے",
            sourceEnglish = "Sahih al-Bukhari 1429",
            sourceUrdu = "صحیح بخاری: حدیث نمبر ۱۴۲۹",
            topicEnglish = "Generosity & Charity",
            topicUrdu = "سخاوت اور خودداری"
        )
    )

    fun getDailyHadith(): Hadith {
        val calendar = Calendar.getInstance()
        val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR)
        val index = dayOfYear % offlineHadiths.size
        return offlineHadiths[index]
    }
}
