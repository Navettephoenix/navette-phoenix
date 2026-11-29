# Navette Phoenix 28 — Politique de confidentialité V20.1 (BROUILLON À VALIDER)

> **NON PUBLIÉ — NE PAS COPIER TEL QUEL SANS VALIDER LES POINTS CI-DESSOUS.**
> Préparé le 29 novembre 2026 pour remplacer la politique de septembre 2025, qui décrivait une application sans formulaire intégré.
> Cette version repose sur la configuration Android et Apps Script de la branche `refonte-v20-verifiee` et sur la page publique existante. La conservation réelle et les informations juridiques nécessitent une validation de Phoenix LTS.

## 1. Responsable du traitement et contact

L'application **Navette Phoenix 28** est exploitée par **Phoenix LTS**, pour le transport de personnes, le transport à la demande et les demandes de devis.

Contact pour les réservations et les droits relatifs aux données : **caro.resanavettephoenix@gmail.com**.
Téléphone réservations : **06 52 75 82 86** ; renseignements : **06 85 70 43 36**.

Adresse et identification juridique affichées sur l'ancienne page :
**141 rue Edgar Quinet, 94100 Saint-Maur-des-Fossés ; SIRET 929 537 165 00011**.
**À VALIDER :** exactitude actuelle de cette adresse, du SIRET, de l'entité juridiquement responsable et de l'adresse électronique des droits RGPD.

## 2. Données traitées

Lorsque vous utilisez le formulaire de réservation ou de devis intégré à l'application, nous traitons les informations que vous fournissez : nom et prénom, téléphone, e-mail, lieux précis de départ et d'arrivée, communes, dates et horaires, éventuel retour, nombre de passagers, bagages et commentaires facultatifs. Les besoins particuliers que vous choisissez de nous communiquer servent à organiser votre déplacement ; évitez d'envoyer des informations médicales non nécessaires.

L'application utilise un identifiant technique d'authentification Firebase pour reconnaître les demandes de cet appareil et présenter leur suivi, notamment la référence et le statut de transmission. Ce n'est pas un compte client nominatif avec mot de passe.

Si vous choisissez **« Mémoriser ce trajet »**, seuls les lieux de départ et d'arrivée sont enregistrés localement sur l'appareil. Vous pouvez supprimer ce favori dans le formulaire. Les coordonnées personnelles et les horaires ne sont pas mémorisés par ce favori.

## 3. Finalités et bases juridiques

Les données servent à enregistrer la demande, calculer une estimation lorsque le trajet entre dans la grille tarifaire, transmettre la demande à Phoenix LTS, répondre au client, préparer un devis et organiser un trajet s'il est confirmé par le service.

**À VALIDER avant publication :** la ou les bases légales par finalité (notamment mesures précontractuelles prises à la demande du client, exécution du contrat, obligations légales et éventuel intérêt légitime pour la sécurité du service). Le simple fait de cocher une information de confidentialité ne suffit pas à justifier tous les traitements.

## 4. Transmission et statut de la réservation

Les demandes sont enregistrées dans **Google Firebase / Cloud Firestore**. Le relais **Google Apps Script** utilise un compte de messagerie Google pour transmettre les informations utiles au service de réservation de Phoenix LTS. Selon les fonctionnalités activées, un e-mail transactionnel récapitulatif peut aussi être adressé à l'e-mail saisi par le client.

Une demande **enregistrée** ou **transmise** n'est **pas une réservation confirmée**. Seule une confirmation explicite par Phoenix LTS confirme le trajet.

## 5. Recherche d'adresse, itinéraires et notifications

Les communes principales sont proposées directement dans l'application. Si vous utilisez la recherche d'adresses, les termes saisis sont adressés au service **Géoplateforme IGN** pour proposer des lieux. Si vous choisissez d'ouvrir un itinéraire dans **Google Maps**, les lieux de départ et d'arrivée sont communiqués à Google pour ouvrir la carte.

Les notifications de suivi, lorsqu'elles sont effectivement disponibles et autorisées, impliquent un identifiant technique de messagerie. **Dans la version actuellement exploitée avec le relais Gmail, le suivi se consulte dans « Mes demandes » ; aucun push automatique n'est annoncé comme actif.**

## 6. Destinataires et transferts

Les personnes habilitées de Phoenix LTS et les fournisseurs techniques strictement nécessaires au fonctionnement du service peuvent accéder aux données qui les concernent. Cela inclut notamment Google Firebase, Google Apps Script et les services cartographiques utilisés volontairement.

Nous ne vendons pas les informations personnelles de réservation. **À VALIDER :** localisation des données, sous-traitants et éventuels transferts de données hors de l'Espace économique européen ainsi que les garanties applicables. Les coordonnées de contact et de course transmises à Google pour les fonctions effectivement utilisées doivent être décrites avec exactitude.

## 7. Durée de conservation

L'ancienne politique publique mentionnait **12 mois après la dernière interaction**, sauf obligations légales contraires. **Cette durée ne peut pas être reprise comme une garantie technique sans vérifier les règles effectives de purge** dans Firestore, les e-mails Gmail et les sauvegardes.

**À COMPLÉTER ET VALIDER AVANT PUBLICATION :** durée ou critère de conservation distinct pour devis, réservations, échanges e-mail, données techniques et éventuelles obligations comptables ; modalités de suppression dans chaque système. Ne pas promettre une suppression automatique qui n'est pas mise en œuvre.

## 8. Sécurité et droits des personnes

Les échanges de l'application utilisent des connexions sécurisées. L'accès aux demandes est limité par l'authentification et les règles d'accès de Firebase. L'équipe doit appliquer des mesures adaptées pour protéger les données et en limiter l'accès.

Selon votre situation et les bases légales, vous disposez de droits d'accès, rectification, effacement, limitation, opposition et portabilité ; vous pouvez contacter **caro.resanavettephoenix@gmail.com** avec l'objet **« Droits RGPD »**. Une demande d'effacement peut également être transmise depuis l'application. Cette action constitue **une demande de traitement**, et non une suppression immédiate garantie.

Les demandes de droits sont traitées conformément au RGPD, **en principe dans un délai d'un mois** (prolongation possible dans les cas prévus). Vous pouvez déposer une réclamation auprès de la **CNIL**.

## 9. Modification de la politique

Cette politique sera actualisée lorsque les fonctionnalités ou les traitements de données changeront. La date de publication effective apparaîtra sur la page publique **https://www.navettephoenix.fr/politique**.

---

## Liste de validation AVANT mise en ligne

- [ ] Confirmer responsable légal, SIRET, adresse, téléphone et courriel RGPD.
- [ ] Valider bases légales selon les finalités et le fonctionnement réellement activé.
- [ ] Arrêter et appliquer les durées de conservation et le traitement des demandes d'effacement.
- [ ] Vérifier sous-traitants, localisation des données et éventuels transferts.
- [ ] Vérifier que l'information sur les accusés e-mail client correspond à l'état d'activation.
- [ ] Retrouver le fichier Google Sites modifiable avec le **compte propriétaire ou éditeur**.
- [ ] Remplacer l'ancienne page, publier la nouvelle version et vérifier l'URL publique.
- [ ] Seulement ensuite réévaluer `ENABLE_CUSTOMER_RECEIPTS_` avec les contrôles techniques de `MISE-EN-SERVICE.md`.

Sources de préparation : contenu de l'ancienne politique publiée, code actuel `MainActivity.kt`, `GoogleMailGateway.kt`, `Code.gs` et recommandations CNIL relatives à l'information et aux droits des personnes.
