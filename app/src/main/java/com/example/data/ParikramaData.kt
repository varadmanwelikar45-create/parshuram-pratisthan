package com.example.data

enum class StopCategory(val labelMarathi: String) {
  ORIGIN("आरंभस्थान"),
  DARSHAN("दर्शन व स्वागत"),
  JYOTIRLING("ज्योतिर्लिंग"),
  SHAKTIPEETH("शक्तिपीठ"),
  SANCTUARY("तीर्थक्षेत्र"),
  FINAL_DESTINATION("मुख्य व अंतिम टप्पा")
}

data class ParikramaStop(
  val number: Int,
  val name: String,
  val regionTag: String,
  val description: String,
  val category: StopCategory
)

object ParikramaData {

  const val TRUST_NAME = "श्री परशुराम प्रतिष्ठान, अहिल्यानगर"
  const val TRUST_TAGLINE = "सेवा • संस्कार • संघटन"
  const val TRUST_MILESTONE = "वर्ष १३ वे"
  const val TRUST_REGISTRATION = "रजि. क्र. MH/987/ दि. ३०-१२-२०१५ / F/19192/2016"

  const val CONTACT_PHONE_RAW = "+919372722372"
  const val CONTACT_PHONE_DISPLAY = "+919372722372"
  const val INSTAGRAM_URL =
    "https://www.instagram.com/shriparshurampratishthan?utm_source=ig_web_button_share_sheet&evlk=ZDNlZDc0MzIxNw=="
  const val INSTAGRAM_HANDLE = "@shriparshurampratishthan"
  const val FACEBOOK_URL = "https://www.facebook.com/profile.php?id=61585092930099"
  const val FACEBOOK_LABEL = "श्री परशुराम प्रतिष्ठान, अहिल्यानगर"

  const val MANDIR_DONATION_TITLE = "श्री परशुराम मंदिर बांधकाम सहकार्य"
  const val MANDIR_DONATION_APPEAL =
    "परशुराम प्रतिष्ठानसाठी आपला छोटासा हातभार खालील स्कॅनरद्वारे देऊ शकता."
  const val MANDIR_DONATION_UPI_ID = "shri9623573@barodampay"
  const val MANDIR_DONATION_PAYEE = "SHRI PARSHURAM PRATISTHAN"

  const val PARIKRAMA_TITLE = "भार्गव दर्शन परिक्रमा"
  const val PARIKRAMA_ROUTE_SUMMARY = "अहिल्यानगर (दिल्ली गेट) ते श्री क्षेत्र जानापाव (मध्य प्रदेश)"

  const val ABOUT_PARAGRAPH_1 =
    "श्री परशुराम प्रतिष्ठान, अहिल्यानगर हे सेवा, संस्कार आणि संघटन या त्रिसूत्रीवर कार्य करणारे सामाजिक व सांस्कृतिक प्रतिष्ठान आहे. काही ध्येयवेड्या व्यक्तींनी सुरू केलेल्या या प्रवासाने आता तेराव्या वर्षात यशस्वीरीत्या वाटचाल सुरू ठेवली आहे."

  const val ABOUT_PARAGRAPH_2 =
    "भगवान श्री परशुराम यांच्या ब्राह्मतेज आणि क्षात्रतेजाच्या आदर्शांतून प्रेरणा घेत, समाजात ऐक्य निर्माण करणे, संस्कार रुजवणे आणि गरजूंपर्यंत सेवा पोहोचवणे हा आमचा मुख्य उद्देश आहे. अक्षय्यतृतीयेनिमित्त आयोजित जन्मोत्सव सोहळा आणि अहिल्यानगरच्या दिल्ली गेटपासून निघणारी भार्गव दर्शन परिक्रमा या माध्यमातून आम्ही महाराष्ट्र व शेजारील तीर्थक्षेत्रांपर्यंत भक्ती, संवाद आणि संघटनाचा सेतू अधिक भक्कम करत आहोत."

  val stops: List<ParikramaStop> = listOf(
    ParikramaStop(
      number = 1,
      name = "अहिल्यानगर (दिल्ली गेट) — आरंभस्थान",
      regionTag = "महाराष्ट्र • प्रस्थान",
      description = "येथून भगवान श्री परशुरामांची मूर्ती व पादुका विराजमान असलेल्या भव्य रथासह आणि भक्तांच्या बसेससह परिक्रमेचे प्रस्थान होते.",
      category = StopCategory.ORIGIN
    ),
    ParikramaStop(
      number = 2,
      name = "छत्रपती संभाजीनगर",
      regionTag = "मराठवाडा • पहिला मोठा थांबा",
      description = "परिक्रमेचा पहिला मोठा थांबा. येथे स्थानिक भक्तांकडून परिक्रमेचे भव्य स्वागत व आरती होऊन श्रींच्या पादुकांचे दर्शन घेता येते.",
      category = StopCategory.DARSHAN
    ),
    ParikramaStop(
      number = 3,
      name = "देऊळगाव राजा",
      regionTag = "विदर्भ • श्री बालाजी दर्शन",
      description = "विदर्भाचे प्रति-तिरुपती म्हणून ओळखल्या जाणाऱ्या प्रसिद्ध श्री बालाजी महाराजांचे दर्शन व आशीर्वाद या टप्प्यावर घेतले जातात.",
      category = StopCategory.SANCTUARY
    ),
    ParikramaStop(
      number = 4,
      name = "सिंदखेड राजा",
      regionTag = "बुलढाणा • राष्ट्रमाता जिजाऊ जन्मभूमी",
      description = "राष्ट्रमाता जिजाऊंची पावन जन्मभूमी. येथे लखुजी जाधव राजवाडा / जिजाऊ सृष्टी आणि ऐतिहासिक परिसरात पालखीचे स्वागत व दर्शन होते.",
      category = StopCategory.DARSHAN
    ),
    ParikramaStop(
      number = 5,
      name = "मेहकर",
      regionTag = "बुलढाणा • श्री शारंगधर बालाजी",
      description = "येथील प्रसिद्ध श्री शारंगधर बालाजी (मेहकर बालाजी) मंदिरात दर्शन घेतले जाते. स्थानिक भक्तांच्या आदरातिथ्याचा आनंद येथे मिळतो.",
      category = StopCategory.SANCTUARY
    ),
    ParikramaStop(
      number = 6,
      name = "वाशिम",
      regionTag = "विदर्भ • पद्मतीर्थ व बालाजी मंदिर",
      description = "ऐतिहासिक व धार्मिक महत्त्व असलेल्या वाशिम येथे शंखनादात स्वागत होते. येथील श्री बालाजी मंदिर आणि पद्मतीर्थ परिसर प्रसिद्ध आहे.",
      category = StopCategory.SANCTUARY
    ),
    ParikramaStop(
      number = 7,
      name = "औंढा नागनाथ",
      regionTag = "हिंगोली • आठवे ज्योतिर्लिंग",
      description = "देशातील १२ ज्योतिर्लिंगांपैकी एक असलेले (आठवे ज्योतिर्लिंग) श्री नागनाथ महादेव मंदिर. येथे भगवान शंकराचे दर्शन घेतले जाते.",
      category = StopCategory.JYOTIRLING
    ),
    ParikramaStop(
      number = 8,
      name = "हिंगोली",
      regionTag = "मराठवाडा • रथ व पादुका दर्शन",
      description = "परिक्रमेच्या मार्गावरील महत्त्वाचा टप्पा जिथे भक्तांकडून रथ आणि पादुकांचे उत्साहात स्वागत व दर्शन सोहळा पार पडतो.",
      category = StopCategory.DARSHAN
    ),
    ParikramaStop(
      number = 9,
      name = "पुसद",
      regionTag = "यवतमाळ • भव्य स्वागत",
      description = "विदर्भातील या शहरात परिक्रमेचे भव्य स्वागत आणि भक्तांसाठी दर्शनाची व्यवस्था असते.",
      category = StopCategory.DARSHAN
    ),
    ParikramaStop(
      number = 10,
      name = "माहूर (माहूरगड)",
      regionTag = "नांदेड • पूर्ण शक्तिपीठ",
      description = "महाराष्ट्रातील साडेतीन शक्तिपीठांपैकी एक पूर्ण शक्तिपीठ. भगवान श्री परशुरामांच्या मातोश्री श्री रेणुका देवीचे मुख्य दर्शन, तसेच दत्तात्रेयांचे शिखर स्थान (दत्त शिखर) व अनसूया माता मंदिर या परिसरात आहेत.",
      category = StopCategory.SHAKTIPEETH
    ),
    ParikramaStop(
      number = 11,
      name = "दिग्रस",
      regionTag = "यवतमाळ • स्वागत व पूजन",
      description = "माहूरनंतरचा थांबा, जिथे स्थानिक मान्यवर व भक्तांच्या उपस्थितीत परिक्रमेचे स्वागत व पूजन केले जाते.",
      category = StopCategory.DARSHAN
    ),
    ParikramaStop(
      number = 12,
      name = "कारंजा (लाडकारंजा)",
      regionTag = "वाशिम • श्री दत्तगुरू जन्मस्थान",
      description = "भगवान दत्तात्रेयांचे दुसरे अवतार श्री नृसिंह सरस्वती स्वामी महाराज यांचे जन्मस्थान. येथे मुख्य गुरु मंदिर, ऋषी मंदिर आणि प्राचीन मंदिरांचे दर्शन घेता येते.",
      category = StopCategory.SANCTUARY
    ),
    ParikramaStop(
      number = 13,
      name = "अकोला",
      regionTag = "विदर्भ • श्री राजराजेश्वर मंदिर",
      description = "विदर्भातील प्रमुख शहर जिथे भार्गव दर्शन परिक्रमेचे जंगी स्वागत होते. येथील श्री राजराजेश्वर मंदिर हे प्रसिद्ध शिवमंदिर आहे.",
      category = StopCategory.SANCTUARY
    ),
    ParikramaStop(
      number = 14,
      name = "खामगाव",
      regionTag = "बुलढाणा • भक्त संमेलन व दर्शन",
      description = "अकोल्यानंतरचा थांबा. येथे मोठ्या प्रमाणावर परशुराम भक्त एकत्र येऊन श्रींच्या मूर्तीचे व पादुकांचे दर्शन घेतात.",
      category = StopCategory.DARSHAN
    ),
    ParikramaStop(
      number = 15,
      name = "मलकापूर",
      regionTag = "महाराष्ट्र सीमा • शेवटचा स्वागत टप्पा",
      description = "परिक्रमेतील महाराष्ट्रातील शेवटचा मोठा स्वागत टप्पा, जिथून यात्रा पुढे मध्य प्रदेशच्या दिशेने जाते.",
      category = StopCategory.DARSHAN
    ),
    ParikramaStop(
      number = 16,
      name = "ओंकारेश्वर (नर्मदा स्नान)",
      regionTag = "मध्य प्रदेश • ज्योतिर्लिंग व नर्मदा स्नान",
      description = "१२ ज्योतिर्लिंगांपैकी एक असलेले श्री ओंकारेश्वर आणि ममलेश्वर महादेव मंदिर. येथे पवित्र नर्मदा नदीत स्नान करून भगवान शंकराचे दर्शन घेतले जाते.",
      category = StopCategory.JYOTIRLING
    ),
    ParikramaStop(
      number = 17,
      name = "श्री क्षेत्र जानापाव (मध्य प्रदेश) — मुख्य आणि अंतिम टप्पा",
      regionTag = "मध्य प्रदेश • भगवान श्री परशुराम जन्मस्थान",
      description = "भगवान श्री परशुराम यांचे जन्मस्थान. पहाटेच्या प्रसन्न वातावरणात येथे भगवान परशुराम, माता रेणुका आणि पिता जमदग्नी ऋषींच्या मंदिरात मुख्य पूजन व महाआरती होते.",
      category = StopCategory.FINAL_DESTINATION
    )
  )

  fun toDevanagariDigits(number: Int): String {
    val devanagariDigits = charArrayOf('०', '१', '२', '३', '४', '५', '६', '७', '८', '९')
    return number.toString().map { ch ->
      if (ch in '0'..'9') devanagariDigits[ch - '0'] else ch
    }.joinToString("")
  }
}
