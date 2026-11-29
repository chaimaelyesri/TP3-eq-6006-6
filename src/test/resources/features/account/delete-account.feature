# language: fr
Fonctionnalité: Supprimer un compte utilisateur
  Un compte utilisateur peut être supprimé s'il n'a aucune réservation
  et si sa planète d'origine n'est pas "Earth" (peu importe les majuscules).

  Scénario: Supprimer un compte sans réservation dont la planète d'origine n'est pas Earth
    Étant donné un compte "johndoe" ayant pour planète d'origine "Mars"
    Quand je supprime le compte "johndoe"
    Alors la réponse a le statut 200

  Scénario: Un compte supprimé n'existe plus
    Étant donné un compte "johndoe" ayant pour planète d'origine "Mars"
    Et le compte "johndoe" a été supprimé
    Quand je consulte le compte "johndoe"
    Alors la réponse a le statut 404
    Et l'erreur retournée est "ACCOUNT_NOT_FOUND"

  Scénario: Un compte supprimé ne peut plus être utilisé pour réserver une croisière
    Étant donné un compte "johndoe" ayant pour planète d'origine "Mars"
    Et le compte "johndoe" a été supprimé
    Quand je réserve la croisière avec le compte "johndoe"
    Alors la réponse a le statut 404
    Et l'erreur retournée est "ACCOUNT_NOT_FOUND"

  Scénario: Un compte supprimé ne peut plus être supprimé à nouveau
    Étant donné un compte "johndoe" ayant pour planète d'origine "Mars"
    Et le compte "johndoe" a été supprimé
    Quand je supprime le compte "johndoe"
    Alors la réponse a le statut 404
    Et l'erreur retournée est "ACCOUNT_NOT_FOUND"

  Scénario: Supprimer un compte inexistant retourne une erreur
    Étant donné aucun compte "inconnu" n'existe
    Quand je supprime le compte "inconnu"
    Alors la réponse a le statut 404
    Et l'erreur retournée est "ACCOUNT_NOT_FOUND"

  Scénario: Un compte ayant une réservation ne peut pas être supprimé
    Étant donné un compte "johndoe" ayant pour planète d'origine "Mars"
    Et le compte "johndoe" a une réservation pour la croisière
    Quand je supprime le compte "johndoe"
    Alors la réponse a le statut 400
    Et l'erreur retournée est "ACCOUNT_CANNOT_BE_DELETED"
    Et le compte "johndoe" existe toujours

  Plan du Scénario: Un compte dont la planète d'origine est Earth ne peut pas être supprimé, peu importe les majuscules
    Étant donné un compte "johndoe" ayant pour planète d'origine "<planète>"
    Quand je supprime le compte "johndoe"
    Alors la réponse a le statut 400
    Et l'erreur retournée est "ACCOUNT_CANNOT_BE_DELETED"
    Et le compte "johndoe" existe toujours

    Exemples:
      | planète |
      | Earth   |
      | EARTH   |
      | earth   |
      | eArTh   |
