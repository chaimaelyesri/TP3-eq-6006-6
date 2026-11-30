# language: fr
Fonctionnalité: Réserver une expérience zéro gravité
  Un voyageur ayant une réservation pour la croisière peut réserver une expérience zéro gravité
  si la date de réservation est avant le départ, s'il ne l'a pas déjà réservée et si l'expérience
  n'est pas complète. Un enfant ne peut la réserver que si un adulte ou un aîné de sa réservation
  l'a déjà réservée. Chaque voyageur reçoit un badge selon sa catégorie.

  Scénario: Un adulte peut réserver une expérience zéro gravité
    Étant donné une réservation pour la croisière avec le voyageur "Alice" de catégorie "ADULT"
    Quand le voyageur "Alice" réserve une expérience zéro gravité
    Alors la réponse a le statut 200

  Scénario: Un aîné peut réserver une expérience zéro gravité
    Étant donné une réservation pour la croisière avec le voyageur "Bob" de catégorie "SENIOR"
    Quand le voyageur "Bob" réserve une expérience zéro gravité
    Alors la réponse a le statut 200

  Scénario: Un adulte qui réserve une expérience zéro gravité gagne le badge ZERO_G
    Étant donné une réservation pour la croisière avec le voyageur "Alice" de catégorie "ADULT"
    Quand le voyageur "Alice" réserve une expérience zéro gravité
    Alors le voyageur "Alice" possède les badges "ZERO_G"

  Scénario: Un aîné qui réserve une expérience zéro gravité gagne les badges ZERO_G et STILL_GOT_IT
    Étant donné une réservation pour la croisière avec le voyageur "Bob" de catégorie "SENIOR"
    Quand le voyageur "Bob" réserve une expérience zéro gravité
    Alors le voyageur "Bob" possède les badges "ZERO_G, STILL_GOT_IT"

  Scénario: Un enfant peut réserver une expérience zéro gravité si un adulte de sa réservation l'a déjà réservée
    Étant donné une réservation pour la croisière avec les voyageurs:
      | nom  | catégorie |
      | Papa | ADULT     |
      | Lili | CHILD     |
    Et le voyageur "Papa" a réservé une expérience zéro gravité
    Quand le voyageur "Lili" réserve une expérience zéro gravité
    Alors la réponse a le statut 200

  Scénario: Un enfant qui réserve une expérience zéro gravité gagne le badge MINI_ZERO_G
    Étant donné une réservation pour la croisière avec les voyageurs:
      | nom  | catégorie |
      | Papa | ADULT     |
      | Lili | CHILD     |
    Et le voyageur "Papa" a réservé une expérience zéro gravité
    Quand le voyageur "Lili" réserve une expérience zéro gravité
    Alors le voyageur "Lili" possède les badges "MINI_ZERO_G"

  Scénario: Un enfant peut réserver une expérience zéro gravité si un aîné de sa réservation l'a déjà réservée
    Étant donné une réservation pour la croisière avec les voyageurs:
      | nom   | catégorie |
      | Mamie | SENIOR    |
      | Lili  | CHILD     |
    Et le voyageur "Mamie" a réservé une expérience zéro gravité
    Quand le voyageur "Lili" réserve une expérience zéro gravité
    Alors le voyageur "Lili" possède les badges "MINI_ZERO_G"

  Scénario: Un enfant seul dans sa réservation ne peut pas réserver une expérience zéro gravité
    Étant donné une réservation pour la croisière avec les voyageurs:
      | nom  | catégorie |
      | Lili | CHILD     |
    Quand le voyageur "Lili" réserve une expérience zéro gravité
    Alors la réponse a le statut 400
    Et l'erreur retournée est "ZERO_GRAVITY_EXPERIENCE_CHILD_CRITERIA"

  Scénario: Un enfant ne peut pas réserver une expérience zéro gravité si l'adulte de sa réservation ne l'a pas encore réservée
    Étant donné une réservation pour la croisière avec les voyageurs:
      | nom  | catégorie |
      | Papa | ADULT     |
      | Lili | CHILD     |
    Quand le voyageur "Lili" réserve une expérience zéro gravité
    Alors la réponse a le statut 400
    Et l'erreur retournée est "ZERO_GRAVITY_EXPERIENCE_CHILD_CRITERIA"

  Scénario: Un voyageur ne peut pas réserver deux fois une expérience zéro gravité
    Étant donné une réservation pour la croisière avec le voyageur "Alice" de catégorie "ADULT"
    Et le voyageur "Alice" a réservé une expérience zéro gravité
    Quand le voyageur "Alice" réserve une expérience zéro gravité
    Alors la réponse a le statut 400
    Et l'erreur retournée est "ZERO_GRAVITY_EXPERIENCE_ALREADY_BOOKED"

  Scénario: Réserver une expérience zéro gravité après le départ de la croisière retourne une erreur
    Étant donné une réservation pour la croisière avec le voyageur "Alice" de catégorie "ADULT"
    Quand le voyageur "Alice" réserve une expérience zéro gravité pour le "2085-02-01T12:00"
    Alors la réponse a le statut 400
    Et l'erreur retournée est "ZERO_GRAVITY_EXPERIENCE_BOOKING_TIME"

  Scénario: Réserver une expérience zéro gravité pour une réservation inexistante retourne une erreur
    Étant donné une réservation pour la croisière avec le voyageur "Alice" de catégorie "ADULT"
    Quand le voyageur "Alice" réserve une expérience zéro gravité avec une réservation inexistante
    Alors la réponse a le statut 404
    Et l'erreur retournée est "TRAVELER_NOT_FOUND"

  Scénario: Réserver une expérience zéro gravité pour un voyageur absent de la réservation retourne une erreur
    Étant donné une réservation pour la croisière avec le voyageur "Alice" de catégorie "ADULT"
    Quand un voyageur inexistant réserve une expérience zéro gravité dans la réservation
    Alors la réponse a le statut 404
    Et l'erreur retournée est "TRAVELER_NOT_FOUND"

  Scénario: Réserver une expérience zéro gravité complète retourne une erreur
    Étant donné l'expérience zéro gravité de la croisière est complète
    Et une réservation pour la croisière avec le voyageur "Alice" de catégorie "ADULT"
    Quand le voyageur "Alice" réserve une expérience zéro gravité
    Alors la réponse a le statut 400
    Et l'erreur retournée est "ZERO_GRAVITY_EXPERIENCE_FULL"
