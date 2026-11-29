# language: fr
Fonctionnalité: Réserver une activité sportive
  Un voyageur ayant une réservation pour la croisière peut réserver une activité sportive
  offerte pour cette croisière (fichier sports.json) s'il fait partie du public cible
  et s'il n'y est pas déjà inscrit. Il reçoit alors un badge selon sa catégorie.

  Plan du Scénario: Un voyageur réserve une activité sportive destinée à son public
    Étant donné une réservation pour la croisière avec le voyageur "Alex" de catégorie "<catégorie>"
    Quand le voyageur "Alex" réserve l'activité sportive "<sport>"
    Alors la réponse a le statut 200

    Exemples:
      | catégorie | sport               |
      | ADULT     | Lunar Rock Climbing |
      | CHILD     | Meteor Dodgeball    |
      | SENIOR    | Moonlight Yoga      |

  Plan du Scénario: Un voyageur de toute catégorie réserve une activité sportive destinée à tous
    Étant donné une réservation pour la croisière avec le voyageur "Alex" de catégorie "<catégorie>"
    Quand le voyageur "Alex" réserve l'activité sportive "Galactic Surfing"
    Alors la réponse a le statut 200

    Exemples:
      | catégorie |
      | ADULT     |
      | CHILD     |
      | SENIOR    |

  Scénario: Un adulte qui réserve sa première activité sportive gagne le badge SPORTY
    Étant donné une réservation pour la croisière avec le voyageur "Alice" de catégorie "ADULT"
    Quand le voyageur "Alice" réserve l'activité sportive "Galactic Surfing"
    Alors le voyageur "Alice" possède les badges "SPORTY"

  Scénario: Un adulte qui possède déjà le badge SPORTY ne gagne pas de nouveau badge
    Étant donné une réservation pour la croisière avec le voyageur "Alice" de catégorie "ADULT"
    Et le voyageur "Alice" a réservé l'activité sportive "Galactic Surfing"
    Quand le voyageur "Alice" réserve l'activité sportive "Orbital Archery"
    Alors le voyageur "Alice" possède les badges "SPORTY"

  Scénario: Un enfant qui réserve sa première activité sportive gagne le badge MINI_SPORTY
    Étant donné une réservation pour la croisière avec le voyageur "Timmy" de catégorie "CHILD"
    Quand le voyageur "Timmy" réserve l'activité sportive "Meteor Dodgeball"
    Alors le voyageur "Timmy" possède les badges "MINI_SPORTY"

  Scénario: Un enfant qui possède déjà le badge MINI_SPORTY ne gagne pas de nouveau badge
    Étant donné une réservation pour la croisière avec le voyageur "Timmy" de catégorie "CHILD"
    Et le voyageur "Timmy" a réservé l'activité sportive "Meteor Dodgeball"
    Quand le voyageur "Timmy" réserve l'activité sportive "Stellar Gymnastics"
    Alors le voyageur "Timmy" possède les badges "MINI_SPORTY"

  Scénario: Un aîné qui réserve sa première activité sportive gagne le badge SPORTY
    Étant donné une réservation pour la croisière avec le voyageur "Bob" de catégorie "SENIOR"
    Quand le voyageur "Bob" réserve l'activité sportive "Moonlight Yoga"
    Alors le voyageur "Bob" possède les badges "SPORTY"

  Scénario: Un aîné qui possède déjà le badge SPORTY gagne aussi le badge SUPER_SPORTY
    Étant donné une réservation pour la croisière avec le voyageur "Bob" de catégorie "SENIOR"
    Et le voyageur "Bob" a réservé l'activité sportive "Moonlight Yoga"
    Quand le voyageur "Bob" réserve l'activité sportive "Jupiter Moons Marathon"
    Alors le voyageur "Bob" possède les badges "SPORTY, SUPER_SPORTY"

  Scénario: Un aîné qui possède déjà le badge SUPER_SPORTY ne gagne pas de nouveau badge
    Étant donné une réservation pour la croisière avec le voyageur "Bob" de catégorie "SENIOR"
    Et le voyageur "Bob" a réservé l'activité sportive "Moonlight Yoga"
    Et le voyageur "Bob" a réservé l'activité sportive "Jupiter Moons Marathon"
    Quand le voyageur "Bob" réserve l'activité sportive "Galactic Surfing"
    Alors le voyageur "Bob" possède les badges "SPORTY, SUPER_SPORTY"

  Scénario: Réserver une activité sportive sans préciser le sport retourne une erreur
    Étant donné une réservation pour la croisière avec le voyageur "Alice" de catégorie "ADULT"
    Quand le voyageur "Alice" réserve une activité sportive sans préciser le sport
    Alors la réponse a le statut 400
    Et l'erreur retournée est "MISSING_PARAMETER"

  Scénario: Réserver une activité sportive sur une croisière inexistante retourne une erreur
    Étant donné une réservation pour la croisière avec le voyageur "Alice" de catégorie "ADULT"
    Quand le voyageur "Alice" réserve l'activité sportive "Galactic Surfing" sur la croisière "CROISIERE_INEXISTANTE"
    Alors la réponse a le statut 404
    Et l'erreur retournée est "CRUISE_NOT_FOUND"

  Scénario: Réserver une activité sportive avec une réservation inexistante retourne une erreur
    Étant donné une réservation pour la croisière avec le voyageur "Alice" de catégorie "ADULT"
    Quand le voyageur "Alice" réserve l'activité sportive "Galactic Surfing" avec une réservation inexistante
    Alors la réponse a le statut 404
    Et l'erreur retournée est "TRAVELER_NOT_FOUND"

  Scénario: Réserver une activité sportive pour un voyageur absent de la réservation retourne une erreur
    Étant donné une réservation pour la croisière avec le voyageur "Alice" de catégorie "ADULT"
    Quand un voyageur inexistant réserve l'activité sportive "Galactic Surfing" dans la réservation
    Alors la réponse a le statut 404
    Et l'erreur retournée est "TRAVELER_NOT_FOUND"

  Plan du Scénario: Réserver une activité sportive non offerte pour la croisière retourne une erreur
    Étant donné une réservation pour la croisière avec le voyageur "Alice" de catégorie "ADULT"
    Quand le voyageur "Alice" réserve l'activité sportive "<sport>"
    Alors la réponse a le statut 404
    Et l'erreur retournée est "SPORT_NOT_FOUND"
    Et le voyageur "Alice" ne possède aucun badge

    Exemples:
      | sport             | cas                                            |
      | Solar Sail Racing | sport offert seulement sur d'autres croisières |
      | Lunar Golf        | sport adulte offert sur d'autres croisières    |
      | Quidditch         | sport inexistant                               |

  Plan du Scénario: Un voyageur hors du public cible ne peut pas réserver l'activité sportive
    Étant donné une réservation pour la croisière avec le voyageur "Alex" de catégorie "<catégorie>"
    Quand le voyageur "Alex" réserve l'activité sportive "<sport>"
    Alors la réponse a le statut 400
    Et l'erreur retournée est "SPORT_NOT_BOOKABLE"
    Et le voyageur "Alex" ne possède aucun badge

    Exemples:
      | catégorie | sport               |
      | ADULT     | Meteor Dodgeball    |
      | ADULT     | Moonlight Yoga      |
      | CHILD     | Lunar Rock Climbing |
      | CHILD     | Moonlight Yoga      |
      | SENIOR    | Lunar Rock Climbing |
      | SENIOR    | Meteor Dodgeball    |

  Plan du Scénario: Une activité sportive dont le public n'est pas géré par USpace n'est réservable par personne
    Étant donné une réservation pour la croisière avec le voyageur "Alex" de catégorie "<catégorie>"
    Quand le voyageur "Alex" réserve l'activité sportive "Space Parkour"
    Alors la réponse a le statut 400
    Et l'erreur retournée est "SPORT_NOT_BOOKABLE"

    Exemples:
      | catégorie |
      | ADULT     |
      | CHILD     |
      | SENIOR    |

  Scénario: Un voyageur ne peut pas réserver une activité sportive à laquelle il est déjà inscrit
    Étant donné une réservation pour la croisière avec le voyageur "Bob" de catégorie "SENIOR"
    Et le voyageur "Bob" a réservé l'activité sportive "Moonlight Yoga"
    Quand le voyageur "Bob" réserve l'activité sportive "Moonlight Yoga"
    Alors la réponse a le statut 400
    Et l'erreur retournée est "SPORT_ALREADY_BOOKED"
    Et le voyageur "Bob" possède les badges "SPORTY"
