package com.phoenix.navette28

import android.app.TimePickerDialog
import android.app.DatePickerDialog
import android.content.DialogInterface
import android.os.Bundle
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.ListView
import android.widget.TextView
import android.widget.TimePicker
import android.widget.LinearLayout
import android.widget.ScrollView
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import com.google.android.gms.tasks.TaskCompletionSource
import com.google.android.gms.tasks.Tasks
import com.google.android.material.button.MaterialButton
import com.google.android.material.checkbox.MaterialCheckBox
import com.google.android.material.textfield.TextInputLayout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowDialog
import java.time.LocalDate
import java.time.Instant
import java.time.ZoneId
import java.util.TimeZone

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [24], qualifiers = "fr-rFR-w360dp-h640dp")
class MainActivityTest {
    @Test fun homeOffersDirectAccessToTheMainActions() {
        Robolectric.buildActivity(MainActivity::class.java).setup().use { controller ->
            val activity = controller.get()
            val window = activity.window.decorView
            assertTrue(window.labels().contains(activity.getString(R.string.app_name)))
            for (label in listOf(
                "Réserver une navette", "Demander un devis", "Nos destinations", "Mes demandes",
                "Notre site officiel", "Politique de confidentialité",
            )) {
                assertTrue(window.button(label).minHeight >= activity.dp(48))
            }
            window.button("Politique de confidentialité").performClick()
            assertTrue(window.labels().contains("Confidentialité et données personnelles"))
            window.button("Retour").performClick()
            assertTrue(window.labels().contains(activity.getString(R.string.app_name)))
        }
    }

    @Test fun emptyTripShowsHelpfulPriceGuidanceInsteadOfQuote() {
        Robolectric.buildActivity(MainActivity::class.java).setup().use { controller ->
            val window = controller.get().window.decorView
            window.button("Réserver une navette").performClick()
            assertTrue(window.labels().contains("Choisissez votre trajet"))
            assertFalse(window.labels().contains("Tarif sur devis"))
        }
    }

    @Test fun calendarUsesTheCorrectMinimumDayWhenThePhoneIsOutsideFrance() {
        val original = TimeZone.getDefault()
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("America/New_York"))
            Robolectric.buildActivity(MainActivity::class.java).setup().use { controller ->
                val window = controller.get().window.decorView
                window.button("Réserver une navette").performClick()
                window.field("Date du départ").editText!!.performClick()
                val picker = (ShadowDialog.getLatestDialog() as DatePickerDialog).datePicker
                assertEquals(LocalDate.now(Booking.PARIS),
                    Instant.ofEpochMilli(picker.minDate).atZone(ZoneId.systemDefault()).toLocalDate())
            }
        } finally {
            TimeZone.setDefault(original)
        }
    }

    @Test fun identicalPlacesHaveNoEstimatedTotalAndCannotBeMemorized() {
        Robolectric.buildActivity(MainActivity::class.java).setup().use { controller ->
            val activity = controller.get()
            val prefs = activity.getSharedPreferences("navette-favorite-trip", android.content.Context.MODE_PRIVATE)
            FavoriteTrip.clear(prefs)
            val window = activity.window.decorView
            window.button("Réserver une navette").performClick()
            window.chooseCommune("Départ", "Senonches")
            window.chooseCommune("Arrivée", "Senonches")
            assertTrue(window.labels().contains("Précisez deux lieux différents"))
            assertFalse(window.descendants().filterIsInstance<TextView>()
                .any { it.isShown && it.text.toString().startsWith("Total :") })
            window.button("Mémoriser ce trajet sur cet appareil").performClick()
            assertNull(FavoriteTrip.load(prefs))
            window.field("Arrivée · Adresse précise").editText!!.setText("Gare routière")
            assertTrue(window.labels().contains("Total : 5 €"))
        }
    }

    @Test
    @Config(sdk = [35])
    fun primaryActionsRemainOutsideTheScrollAndAboveTheKeyboardAtEveryStep() {
        val draft = Bundle().apply {
            putString("screen", "TRIP")
            putBundle("form", Bundle().apply {
                putString("departureCommune", "Senonches")
                putString("arrivalCommune", "Digny")
                putString("departure", "Senonches")
                putString("arrival", "Digny")
                putString("date", LocalDate.now(Booking.PARIS).plusDays(2).toString())
                putString("time", "10:00")
            })
        }
        Robolectric.buildActivity(MainActivity::class.java).setup(draft).use { controller ->
            val activity = controller.get()
            val window = activity.window.decorView
            fun checkAction(label: String) {
                val page = activity.findViewById<ViewGroup>(android.R.id.content).getChildAt(0)
                val insets = WindowInsetsCompat.Builder()
                    .setInsets(WindowInsetsCompat.Type.statusBars(), Insets.of(0, 28, 0, 0))
                    .setInsets(WindowInsetsCompat.Type.displayCutout(), Insets.of(0, 44, 0, 0))
                    .setInsets(WindowInsetsCompat.Type.navigationBars(), Insets.of(0, 0, 0, 24))
                    .setInsets(WindowInsetsCompat.Type.ime(), Insets.of(0, 0, 0, 210))
                    .build()
                ViewCompat.dispatchApplyWindowInsets(page, insets)
                assertEquals(44, page.paddingTop)
                assertEquals(210, page.paddingBottom)
                val content = activity.findViewById<View>(android.R.id.content)
                content.measure(View.MeasureSpec.makeMeasureSpec(activity.dp(360), View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(activity.dp(760), View.MeasureSpec.EXACTLY))
                content.layout(0, 0, activity.dp(360), activity.dp(760))
                val button = window.button(label)
                val scroll = activity.findViewById<ScrollView>(R.id.screen_scroll)
                val footer = (page as LinearLayout).getChildAt(page.childCount - 1)
                assertTrue(footer.top >= scroll.bottom)
                assertTrue(footer.bottom <= page.height - page.paddingBottom)
                val location = IntArray(2)
                button.getLocationInWindow(location)
                assertTrue(location[0] >= activity.dp(20))
                assertTrue(location[0] + button.width <= content.width - activity.dp(20))
                scroll.fullScroll(View.FOCUS_DOWN)
                assertEquals(44, page.paddingTop)
                assertTrue(button.isShown)
            }
            checkAction("Continuer")
            window.button("Continuer").performClick()
            checkAction("Vérifier ma demande")
            window.field("Nom et prénom").editText!!.setText("Client test")
            window.field("Téléphone").editText!!.setText("0600000000")
            window.field("E-mail").editText!!.setText("test@example.test")
            window.descendants().filterIsInstance<MaterialCheckBox>().single().isChecked = true
            window.button("Vérifier ma demande").performClick()
            checkAction("Envoyer ma demande")
        }
    }

    @Test fun aSavedFavoriteCanBeReusedAndDeletedWithoutContactData() {
        Robolectric.buildActivity(MainActivity::class.java).setup().use { controller ->
            val activity = controller.get()
            val prefs = activity.getSharedPreferences("navette-favorite-trip", android.content.Context.MODE_PRIVATE)
            FavoriteTrip.clear(prefs)
            try {
                val window = activity.window.decorView
                window.button("Réserver une navette").performClick()
                window.chooseCommune("Départ", "Senonches")
                window.chooseCommune("Arrivée", "La Loupe")
                window.button("Mémoriser ce trajet sur cet appareil").performClick()
                ShadowDialog.getLatestDialog().dismiss()
                window.button("Retour").performClick()
                window.button("Réserver une navette").performClick()
                window.button("Reprendre mon trajet favori").performClick()
                assertEquals("Senonches", window.field("Départ · Commune").editText!!.text.toString())
                assertEquals("La Loupe", window.field("Arrivée · Commune").editText!!.text.toString())
                assertNull(FavoriteTrip.load(prefs)?.get("email"))
                window.button("Supprimer ce trajet mémorisé").performClick()
                assertNull(FavoriteTrip.load(prefs))
            } finally {
                FavoriteTrip.clear(prefs)
            }
        }
    }

    @Test fun addressSearchRequiresCommuneAndThreeCharactersBeforeConnecting() {
        Robolectric.buildActivity(MainActivity::class.java).setup().use { controller ->
            val window = controller.get().window.decorView
            window.button("Réserver une navette").performClick()
            // Deux sections possèdent le même libellé : ouvrir celle du départ.
            window.descendants().filterIsInstance<MaterialButton>()
                .first { it.text.toString() == "Recherche d’adresse (optionnelle)  +" }
                .performClick()
            val search = window.descendants().filterIsInstance<MaterialButton>()
                .first { it.text.toString() == "Rechercher une adresse (IGN)" }
            search.performClick()
            assertTrue(window.labels().contains("Choisissez d’abord votre commune."))
            window.chooseCommune("Départ", "Senonches")
            val detail = window.field("Départ · Adresse précise").editText!!
            detail.setText("ru")
            search.performClick()
            assertEquals("Saisissez au moins trois caractères avant de rechercher.", detail.error.toString())
        }
    }

    @Test fun bookingHighlightsMissingCommuneAndUpdatesEstimatedPrice() {
        Robolectric.buildActivity(MainActivity::class.java).setup().use { controller ->
            val window = controller.get().window.decorView
            window.button("Réserver une navette").performClick()
            window.button("Continuer").performClick()
            assertTrue(window.labels().contains("Choisissez votre commune de départ."))
            window.chooseCommune("Départ", "Digny")
            window.chooseCommune("Arrivée", "Senonches")
            assertTrue(window.labels().contains("Zone 2 · 6 € par passager"))
            assertTrue(window.labels().contains("Total : 6 €"))
            val increase = window.descendants().single { it.contentDescription == "Ajouter un passager" }
            repeat(2) { increase.performClick() }
            assertTrue(window.labels().contains("Total : 18 €"))
            window.descendants().filterIsInstance<MaterialCheckBox>().single().isChecked = true
            assertTrue(window.labels().contains("Total aller-retour : 36 €"))
        }
    }

    @Test fun quoteCanBeReviewedAndEditedWithoutReenteringDetails() {
        Robolectric.buildActivity(MainActivity::class.java).setup().use { controller ->
            var window = controller.get().window.decorView
            window.button("Demander un devis").performClick()
            window.chooseCommune("Départ", "Senonches")
            window.chooseCommune("Arrivée", "La Loupe")
            window.field("Date du départ").editText!!.performClick()
            val day = LocalDate.now(Booking.PARIS).plusDays(7)
            val datePicker = ShadowDialog.getLatestDialog() as DatePickerDialog
            datePicker.datePicker.updateDate(day.year, day.monthValue - 1, day.dayOfMonth)
            datePicker.getButton(DialogInterface.BUTTON_POSITIVE).performClick()
            shadowOf(Looper.getMainLooper()).idle()
            assertEquals(Booking.displayDate(day.toString()), window.field("Date du départ").editText!!.text.toString())
            window.field("Heure de prise en charge").editText!!.performClick()
            val timePicker = ShadowDialog.getLatestDialog() as TimePickerDialog
            timePicker.window!!.decorView.descendants().filterIsInstance<TimePicker>().single().apply {
                hour = 10
                minute = 15
            }
            timePicker.getButton(DialogInterface.BUTTON_POSITIVE).performClick()
            shadowOf(Looper.getMainLooper()).idle()
            assertEquals("10:15", window.field("Heure de prise en charge").editText!!.text.toString())
            val increase = window.descendants().single { it.contentDescription == "Ajouter un passager" }
            repeat(3) { increase.performClick() }
            assertFalse(increase.isEnabled)
            window.button("Continuer").performClick()
            window.field("Nom et prénom").editText!!.setText("Client démo")
            window.field("Téléphone").editText!!.setText("0600000000")
            window.field("E-mail").editText!!.setText("client@example.test")
            window.descendants().filterIsInstance<MaterialCheckBox>().single().isChecked = true
            window.button("Vérifier ma demande").performClick()
            assertTrue(window.labels().containsAll(listOf("4 passagers · 0 bagage", "Client démo", "Tarif sur devis")))
            window.button("Modifier le trajet").performClick()
            window.chooseCommune("Arrivée", "Autre commune")
            window.field("Arrivée · Adresse précise").editText!!.setText("Gare de Chartres")
            controller.recreate()
            window = controller.get().window.decorView
            assertEquals("Gare de Chartres", window.field("Arrivée · Adresse précise").editText!!.text.toString())
            window.button("Enregistrer les modifications").performClick()
            assertTrue(window.labels().containsAll(listOf("Gare de Chartres", "client@example.test")))
            window.button("Modifier mes coordonnées").performClick()
            window.field("Nom et prénom").editText!!.setText("Édition annulée")
            window.button("Retour").performClick()
            assertTrue(window.labels().contains("Client démo"))
            assertFalse(window.labels().contains("Édition annulée"))
        }
    }

    @Test fun anOtherCommuneCanStillBeUsedForMapsAndQuote() {
        if (!BuildConfig.GOOGLE_MAIL) return
        Robolectric.buildActivity(MainActivity::class.java).setup().use { controller ->
            val window = controller.get().window.decorView
            window.button("Réserver une navette").performClick()
            window.chooseCommune("Départ", "Autre commune")
            window.field("Départ · Adresse précise").editText!!.setText("8 rue de l’Église & du Parc")
            window.chooseCommune("Arrivée", "La Loupe")
            window.field("Arrivée · Adresse précise").editText!!.setText("Gare")
            assertTrue(window.labels().contains("Tarif sur devis"))
            window.button("Voir dans Google Maps").performClick()
            val uri = shadowOf(controller.get()).nextStartedActivity.data!!
            assertEquals("www.google.com", uri.host)
            assertEquals("8 rue de l’Église & du Parc", uri.getQueryParameter("origin"))
            assertEquals("La Loupe · Gare", uri.getQueryParameter("destination"))
        }
    }

    @Test fun aPendingRequestSurvivesRecreationAndShowsOneReceipt() {
        val saved = Bundle().apply { putString("screen", "REVIEW") }
        Robolectric.buildActivity(MainActivity::class.java).setup(saved).use { controller ->
            val result = TaskCompletionSource<SubmissionReceipt>()
            val submission = ViewModelProvider(controller.get())[ReservationSubmission::class.java]
            val pending = submission.start { result.task }
            assertSame(pending, submission.start { error("Duplicate submission") })
            controller.recreate()
            val window = controller.get().window.decorView
            assertFalse(window.button("Envoi en cours…").isEnabled)
            result.setResult(SubmissionReceipt("NP-DEMO", "PENDING", false))
            shadowOf(Looper.getMainLooper()).idle()
            assertTrue(window.labels().containsAll(listOf("Demande enregistrée", "NP-DEMO", "◷  2. Transmission en attente")))
            assertNull(submission.pending)
            controller.recreate()
            assertTrue(controller.get().window.decorView.labels().contains("NP-DEMO"))
        }
    }

    @Test fun staleTransmissionAdvisesCheckingInsteadOfResending() {
        val now = 1_900_000_000_000L
        val old = now - 21 * 60 * 1000L
        assertNull(transmissionWarning("PENDING", now - 19 * 60 * 1000L, now))
        assertNull(transmissionWarning("SENT", old, now))
        assertNull(transmissionWarning("CONFIRMED", old, now))
        assertNull(transmissionWarning("PENDING", null, now))
        assertNotNull(transmissionWarning("PENDING", old, now))
        assertNull(transmissionWarning("SENDING", old, now))
        assertNull(transmissionWarning("SENDING", old, now, now - 10 * 60 * 1000L))
        val ambiguous = transmissionWarning("SENDING", old, now, old)!!
        assertTrue(ambiguous.contains("peut-être été envoyé"))
        assertTrue(ambiguous.contains("avant toute nouvelle demande"))
    }

    @Test fun oldPendingCardWarnsWithoutSuggestingToResend() {
        Robolectric.buildActivity(MainActivity::class.java).setup().use { controller ->
            val content = controller.get().column()
            val old = System.currentTimeMillis() - 21 * 60 * 1000L
            val first = RequestSummary("NP-LATE", "PENDING", createdAtMillis = old)
            var next = Tasks.forResult(listOf(first))
            content.requestHistory("NP-LATE") { next }
            shadowOf(Looper.getMainLooper()).idle()
            assertTrue(content.labels().any { it.contains("Transmission plus longue que prévu") })
            assertTrue(content.labels().any { it.contains("Ne renvoyez pas la même demande") })
            next = Tasks.forResult(listOf(first.copy(status = "SENT")))
            content.button("Actualiser").performClick()
            shadowOf(Looper.getMainLooper()).idle()
            assertFalse(content.labels().any { it.contains("Transmission plus longue que prévu") })
        }
    }

    @Test fun historyKeepsLastResultsOnErrorAndRefreshesTheirStatus() {
        Robolectric.buildActivity(MainActivity::class.java).setup().use { controller ->
            val activity = controller.get()
            val content = activity.column()
            activity.setContentView(content)
            val first = RequestSummary("NP-DEMO", "PENDING", "DEVIS", "Senonches", "La Loupe", "2027-04-16", "10:15")
            var next = Tasks.forResult(listOf(first, RequestSummary("NP-OLD", "CONFIRMED")))
            content.requestHistory("NP-DEMO") { next }
            shadowOf(Looper.getMainLooper()).idle()
            assertTrue(content.labels().containsAll(listOf("Demande de devis", "16 avril 2027 à 10:15",
                "Senonches  →  La Loupe", statusShortLabel("CONFIRMED"))))
            assertEquals(2, content.buttons("Voir les détails").size)
            content.buttons("Voir les détails").forEach { it.performClick() }
            assertTrue(content.labels().containsAll(listOf("Départ", "Senonches",
                "RÉFÉRENCE DE LA DEMANDE", "NP-OLD", statusLabel("CONFIRMED"))))
            assertEquals(2, content.buttons("Copier la référence").size)
            next = Tasks.forException(IllegalStateException("offline"))
            content.button("Actualiser").performClick()
            shadowOf(Looper.getMainLooper()).idle()
            assertTrue(content.labels().containsAll(listOf(activity.getString(R.string.history_retry), "NP-DEMO", "NP-OLD")))
            next = Tasks.forResult(listOf(first.copy(status = "SENT")))
            content.button("Actualiser").performClick()
            shadowOf(Looper.getMainLooper()).idle()
            assertTrue(content.labels().contains(statusShortLabel("SENT")))
            assertFalse(content.labels().contains(statusShortLabel("PENDING")))
        }
    }

    private fun View.chooseCommune(label: String, commune: String) {
        field("$label · Commune").editText!!.performClick()
        val dialog = ShadowDialog.getLatestDialog()
        val list = dialog.window!!.decorView.descendants().filterIsInstance<ListView>().single()
        val position = (0 until list.adapter.count).single {
            list.adapter.getItem(it).toString() == commune
        }
        list.performItemClick(null, position, list.adapter.getItemId(position))
    }

    private fun View.field(hint: String) =
        descendants().filterIsInstance<TextInputLayout>().single { it.hint == hint }

    private fun View.descendants(): Sequence<View> = sequence {
        yield(this@descendants)
        if (this@descendants is ViewGroup) {
            for (index in 0 until childCount) yieldAll(getChildAt(index).descendants())
        }
    }

    private fun View.labels() = descendants().filterIsInstance<TextView>().map { it.text.toString() }.toSet()

    private fun View.buttons(label: String) =
        descendants().filterIsInstance<MaterialButton>().filter { it.text.toString() == label }.toList()

    private fun View.button(label: String) =
        descendants().filterIsInstance<MaterialButton>().single { it.text.toString() == label }
}
