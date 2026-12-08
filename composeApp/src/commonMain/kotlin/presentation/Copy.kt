package presentation

import domain.Day
import domain.Edition
import domain.Language

/** One review quote, shortened with an ellipsis but never reworded (source: files/reviews.json). */
data class Quote(val name: String, val year: Int, val month: Int, val it: String, val en: String)

val Quotes = listOf(
    Quote(
        "Faye", 2026, 2,
        it = "Appartamento meravigliosamente spazioso con balcone e una vista mozzafiato. Abbiamo ammirato l'alba e il tramonto.",
        en = "Wonderfully spacious apartment with a balcony and a breathtaking view. We admired the sunrise and sunset.",
    ),
    Quote(
        "Gianni", 2025, 8,
        it = "La zona è tranquilla e centrale al tempo stesso: in soli 5 minuti a piedi c'è un supermercato, vari ristoranti, pizzerie… la casa di Davide è perfetta come base per escursioni e per la sorprendente quantità di attività che offre la val di Sole.",
        en = "The area is quiet and central at the same time: in just a 5-minute walk there is a supermarket, various restaurants, pizzerias… Davide's house is perfect as a base for excursions and for the surprising amount of activities that the Val di Sole offers.",
    ),
    Quote(
        "Maria", 2024, 8,
        it = "L'appartamento è perfetto, pulitissimo e curato in ogni dettaglio, la cucina è accessoriata con tutto l'occorrente. Posizione comodissima e vicino a tutto.",
        en = "The apartment is perfect, very clean and cared for in every detail, the kitchen is equipped with everything you need. Convenient location and close to everything.",
    ),
    Quote(
        "Carlo", 2025, 7,
        it = "Balcone con vista sulla vallata… Accoglienza calorosa. Disponibilità per qualsiasi problema. La signora Dolores (mamma di Davide) ci ha \"coccolati\" con i suoi dolci e le primizie del suo orto.",
        en = "Balcony with valley view… Warm welcome. Availability for any problem. Mrs. Dolores (Davide's mother) \"pampered\" us with her sweets and the first fruits of her garden.",
    ),
    Quote(
        "Ilario", 2024, 8,
        it = "Davide e la sua famiglia sono stati squisitamente gentili e disponibili, ben oltre le aspettative. Se tornerò a Malè saranno la mia prima scelta.",
        en = "Davide and his family were exquisitely kind and helpful, far beyond expectations. If I go back to Malè, they'll be my first choice.",
    ),
    Quote(
        "Mauro", 2023, 8,
        it = "Posizione strategica in una valle molto bella e piena di possibilità. Paesino (Malè) delizioso.",
        en = "Strategic location in a very beautiful valley full of possibilities. Delightful village (Malè).",
    ),
)

class Copy(val language: Language) {
    private val it = language == Language.ITALIANO
    private fun t(italian: String, english: String) = if (it) italian else english

    // Edition and header
    fun edition(edition: Edition, year: String) = when (edition) {
        Edition.WINTER -> t("EDIZIONE INVERNO $year", "WINTER EDITION $year")
        Edition.SUMMER -> t("EDIZIONE ESTATE $year", "SUMMER EDITION $year")
    }
    val switchToItalian = "Italiano"
    val switchToEnglish = "English"
    val place = "MALÈ · VAL DI SOLE"
    val hook = t(
        "Un appartamento per tre a Malè, a tre minuti a piedi dal centro. Prenota direttamente con noi: miglior prezzo garantito.",
        "An apartment for three in Malè, a three-minute walk from the town centre. Book directly with us: best price guaranteed.",
    )
    fun heroPins(edition: Edition) = when (edition) {
        Edition.WINTER -> listOf(t("PISTE · SENZA AUTO", "SLOPES · NO CAR NEEDED"), t("CENTRO · 3 MIN A PIEDI", "TOWN · 3 MIN WALK"))
        Edition.SUMMER -> listOf(t("VAL DI PEIO · MEZZ'ORA", "VAL DI PEIO · HALF AN HOUR"), t("CENTRO · 3 MIN A PIEDI", "TOWN · 3 MIN WALK"))
    }
    fun heroPhotoDescription(edition: Edition) = when (edition) {
        Edition.WINTER -> t("Vista innevata su Malè dal balcone", "Snowy view over Malè from the balcony")
        Edition.SUMMER -> t("Vista sulla valle e sulle cime dal balcone", "View of the valley and peaks from the balcony")
    }

    /** The printer's legend: the same specs, the same order, everywhere they appear. */
    val legend = listOf(
        t("3 ospiti", "3 guests"),
        t("2 camere", "2 bedrooms"),
        t("1 bagno", "1 bathroom"),
        t("2° piano, senza ascensore", "2nd floor, no lift"),
        t("parcheggio privato", "private parking"),
    )

    // Booking strip
    val arrival = t("ARRIVO", "ARRIVAL")
    val departure = t("PARTENZA", "DEPARTURE")
    val guests = t("OSPITI", "GUESTS")
    val pick = t("Scegli", "Pick")
    val sendWhatsApp = t("Scrivici su WhatsApp", "Message us on WhatsApp")
    val needDates = t("Scegli le date di arrivo e partenza per scriverci.", "Pick your arrival and departure dates to message us.")
    val needDeparture = t("Manca la data di partenza.", "Your departure date is missing.")
    val ready = t("Si apre WhatsApp con il messaggio già scritto.", "WhatsApp opens with your message ready to send.")
    val maxGuests = t("Al massimo 3 ospiti.", "3 guests at most.")
    val fewerGuests = t("Un ospite in meno", "One guest fewer")
    val moreGuests = t("Un ospite in più", "One guest more")
    val rating = t("4,91 · 33 recensioni su Airbnb", "4.91 · 33 reviews on Airbnb")
    val call = t("Chiama", "Call")
    val email = "Email"

    fun nights(n: Int) = if (it) (if (n == 1) "1 notte" else "$n notti") else (if (n == 1) "1 night" else "$n nights")

    private val monthsShortIt = listOf("GEN", "FEB", "MAR", "APR", "MAG", "GIU", "LUG", "AGO", "SET", "OTT", "NOV", "DIC")
    private val monthsShortEn = listOf("JAN", "FEB", "MAR", "APR", "MAY", "JUN", "JUL", "AUG", "SEP", "OCT", "NOV", "DEC")
    private val monthsIt = listOf("gennaio", "febbraio", "marzo", "aprile", "maggio", "giugno", "luglio", "agosto", "settembre", "ottobre", "novembre", "dicembre")
    private val monthsEn = listOf("January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December")

    fun shortDate(day: Day) = "${day.day} ${(if (it) monthsShortIt else monthsShortEn)[day.month - 1]}"
    fun longDate(day: Day) = "${day.day} ${(if (it) monthsIt else monthsEn)[day.month - 1]} ${day.year}"
    fun monthTitle(year: Int, month: Int) = "${(if (it) monthsIt else monthsEn)[month - 1].uppercase()} $year"
    fun monthYear(year: Int, month: Int) = "${(if (it) monthsIt else monthsEn)[month - 1].replaceFirstChar { c -> c.uppercase() }} $year"
    val weekdays = if (it) listOf("L", "M", "M", "G", "V", "S", "D") else listOf("M", "T", "W", "T", "F", "S", "S")

    fun whatsAppMessage(arrival: Day, departure: Day, guests: Int): String {
        val nights = arrival.nightsUntil(departure)
        return if (it) {
            "Ciao! Vorrei soggiornare a Peak paradise dal ${longDate(arrival)} al ${longDate(departure)} " +
                "(${nights(nights)}), per ${if (guests == 1) "1 ospite" else "$guests ospiti"}. È disponibile?"
        } else {
            "Hi! I'd like to stay at Peak paradise from ${longDate(arrival)} to ${longDate(departure)} " +
                "(${nights(nights)}), for ${if (guests == 1) "1 guest" else "$guests guests"}. Is it available?"
        }
    }
    val emailSubject = t("Soggiorno a Peak paradise", "Stay at Peak paradise")

    // Calendar sheet
    val calendarTitleArrival = t("Quando arrivi?", "When do you arrive?")
    val calendarTitleDeparture = t("Quando riparti?", "When do you leave?")
    val previousMonth = t("Mese precedente", "Previous month")
    val nextMonth = t("Mese successivo", "Next month")
    val done = t("Fatto", "Done")
    val close = t("Chiudi", "Close")

    // La casa
    val houseHeading = t("LA CASA", "THE APARTMENT")
    val houseBody = t(
        "Un appartamento ampio al secondo piano di una piccola palazzina. Soggiorno con balcone sulla valle, cucina abitabile con lavastoviglie, una camera matrimoniale e una singola, bagno con doccia e lavatrice.",
        "A spacious apartment on the second floor of a small building. A living room with a balcony over the valley, an eat-in kitchen with a dishwasher, a double and a single bedroom, and a bathroom with a shower and washing machine.",
    )
    val houseIncluded = t(
        "Lenzuola e asciugamani inclusi · wifi veloce, velocità verificata · deposito bagagli prima e dopo il soggiorno",
        "Bed linen and towels included · fast wifi, speed verified · luggage drop-off before and after your stay",
    )
    val rooms = listOf(
        t("SOGGIORNO", "LIVING ROOM"),
        t("CUCINA", "KITCHEN"),
        t("MATRIMONIALE", "DOUBLE ROOM"),
        t("SINGOLA", "SINGLE ROOM"),
        t("BAGNO", "BATHROOM"),
        t("BALCONE", "BALCONY"),
    )

    // Due stagioni
    val seasonsHeading = t("DUE STAGIONI", "TWO SEASONS")
    val seasonsBody = t(
        "Lo stesso appartamento, due valli diverse. Questa pagina si ristampa da sola a ogni stagione; puoi anche stampare l'altra edizione adesso.",
        "One apartment, two different valleys. This page reprints itself every season; you can also print the other edition now.",
    )
    fun seasonName(edition: Edition) = when (edition) {
        Edition.WINTER -> t("INVERNO", "WINTER")
        Edition.SUMMER -> t("ESTATE", "SUMMER")
    }
    fun seasonMonths(edition: Edition) = when (edition) {
        Edition.WINTER -> t("NOVEMBRE – APRILE", "NOVEMBER – APRIL")
        Edition.SUMMER -> t("MAGGIO – OTTOBRE", "MAY – OCTOBER")
    }
    fun seasonFacts(edition: Edition) = when (edition) {
        Edition.WINTER -> listOf(
            t("Folgarida-Marilleva e Madonna di Campiglio a pochi minuti", "Folgarida-Marilleva and Madonna di Campiglio a few minutes away"),
            t("Impianti raggiungibili senza auto", "Ski lifts reachable without a car"),
            t("Riscaldamento centralizzato dal 1° novembre al 30 aprile", "Central heating from 1 November to 30 April"),
        )
        Edition.SUMMER -> listOf(
            t("Sentieri in Val di Peio e Val di Rabbi, a mezz'ora", "Trails in Val di Peio and Val di Rabbi, half an hour away"),
            t("Escursioni, bici e rafting sul Noce", "Hiking, cycling and rafting on the Noce"),
            t("Il Parco Nazionale dello Stelvio alle porte", "Stelvio National Park on the doorstep"),
        )
    }
    val printingNow = t("IN STAMPA ORA", "ON THE PRESS NOW")
    fun printOther(edition: Edition) = when (edition) {
        Edition.WINTER -> t("Stampa l'edizione invernale", "Print the winter edition")
        Edition.SUMMER -> t("Stampa l'edizione estiva", "Print the summer edition")
    }

    // Reviews
    val reviewsHeading = t("DICONO DI NOI", "WHAT GUESTS SAY")
    val reviewsIntro = t(
        "4,91 su 5 da 33 recensioni su Airbnb, il 91% a cinque stelle.",
        "4.91 out of 5 from 33 reviews on Airbnb, 91% of them five stars.",
    )
    fun quoteText(q: Quote) = if (it) q.it else q.en
    fun quoteByline(q: Quote) = "${q.name.uppercase()} · ${monthYear(q.year, q.month).uppercase()}"
    val translatedNote = "Translated from Italian by Airbnb"
    val readAllReviews = t("Leggi tutte le recensioni su Airbnb", "Read every review on Airbnb")

    // Dove siamo
    val whereHeading = t("DOVE SIAMO", "WHERE WE ARE")
    val addressLines = listOf("VIA MOLINI 21", "38027 MALÈ (TN)")
    val whereFacts = listOf(
        t("Centro" , "Town centre") to t("3 min a piedi", "3 min walk"),
        t("Supermercato", "Supermarket") to t("3 min a piedi", "3 min walk"),
        t("Piste", "Slopes") to t("senza auto", "no car needed"),
        t("Parcheggio", "Parking") to t("privato, gratuito", "private, free"),
    )
    val openMaps = t("Apri in Google Maps", "Open in Google Maps")
    val windowPhoto = t("La valle vista dalla finestra", "The valley from the window")

    // Close
    val closeHeading = t("SCRIVICI PER LE TUE DATE", "SEND US YOUR DATES")
    val closeAlternatives = t("Preferisci parlare? Chiamaci al ", "Rather talk? Call us on ")
    val closeOrEmail = t(" oppure scrivi a ", " or write to ")

    // Guests
    val guestsHeading = t("PER CHI È GIÀ QUI", "ALREADY STAYING WITH US")
    val guestsArriveTitle = t("Come arrivare", "Getting here")
    val guestsArriveBody = "Via Molini 21, 38027 Malè, Trentino, " + t("Italia", "Italy")
    val wifiTitle = "Wifi"
    val wifiNetwork = t("Rete", "Network")
    val wifiPassword = "Password"
    val copyPassword = t("Copia password", "Copy password")
    val copied = t("Copiata", "Copied")
    val heatingTitle = t("Riscaldamento", "Heating")
    val heatingBody = t(
        "Il riscaldamento è centralizzato: acceso dal 1° novembre al 30 aprile.",
        "The heating is central: on from 1 November to 30 April.",
    )
    val helpTitle = t("Serve aiuto?", "Need help?")

    val footer = "PEAK PARADISE · VIA MOLINI 21 · 38027 MALÈ (TN)"
}
