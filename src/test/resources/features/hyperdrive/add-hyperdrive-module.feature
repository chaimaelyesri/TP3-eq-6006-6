# language: fr
Fonctionnalité: Ajouter un module d'hyperpropulsion
  Un module d'hyperpropulsion peut être ajouté à une croisière existante.
  La croisière par défaut JUPITER_MOONS_EXPLORATION_2085 débute le 2085-01-25T12:00 et se termine le 2085-02-01T12:00.
  Un module est activé à 01:00 le jour de son activation.

  Scénario: Ajouter un module d'hyperpropulsion valide à la croisière
    Quand j'ajoute un module d'hyperpropulsion valide à la croisière
    Alors la réponse a le statut 201

  Scénario: Un module d'hyperpropulsion ajouté peut être récupéré par son id dans la croisière
    Étant donné le module d'hyperpropulsion "HY-77-V" activé le "2085-01-26" pendant 2 jours a été ajouté à la croisière
    Quand je consulte la croisière
    Alors la réponse a le statut 200
    Et la croisière contient le module d'hyperpropulsion "HY-77-V" avec une puissance de 85, activé du "2085-01-26T01:00" au "2085-01-28T01:00"

  Scénario: Ajouter un module qui s'active à la désactivation du module précédent
    Étant donné le module d'hyperpropulsion "HY-77-V" activé le "2085-01-26" pendant 2 jours a été ajouté à la croisière
    Quand j'ajoute à la croisière le module d'hyperpropulsion "HY-88-W" activé le "2085-01-28" pendant 1 jour
    Alors la réponse a le statut 201
    Et la croisière contient 2 modules d'hyperpropulsion

  Plan du Scénario: Ajouter un module dont l'identifiant respecte le format HY-{1 à 3 chiffres}-{1 lettre majuscule}
    Quand j'ajoute à la croisière le module d'hyperpropulsion "<id>" activé le "2085-01-26" pendant 2 jours
    Alors la réponse a le statut 201

    Exemples:
      | id       |
      | HY-1-A   |
      | HY-12-B  |
      | HY-123-C |

  Plan du Scénario: Ajouter un module sans un champ obligatoire retourne une erreur
    Quand j'ajoute à la croisière un module d'hyperpropulsion sans le champ "<champ>"
    Alors la réponse a le statut 400
    Et l'erreur retournée est "MISSING_PARAMETER"
    Et la croisière ne contient pas le module d'hyperpropulsion "HY-77-V"

    Exemples:
      | champ          |
      | id             |
      | powerLevel     |
      | activationDays |
      | activationDate |

  Plan du Scénario: Ajouter un module dont un champ entier vaut 0 est considéré comme un champ manquant
    Quand j'ajoute à la croisière un module d'hyperpropulsion dont le champ "<champ>" vaut "0"
    Alors la réponse a le statut 400
    Et l'erreur retournée est "MISSING_PARAMETER"

    Exemples:
      | champ          |
      | powerLevel     |
      | activationDays |

  Plan du Scénario: Ajouter un module dont un champ entier est négatif retourne une erreur
    Quand j'ajoute à la croisière un module d'hyperpropulsion dont le champ "<champ>" vaut "<valeur>"
    Alors la réponse a le statut 400
    Et l'erreur retournée est "INVALID_PARAMETER"
    Et la croisière ne contient pas le module d'hyperpropulsion "HY-77-V"

    Exemples:
      | champ          | valeur |
      | powerLevel     | -1     |
      | powerLevel     | -85    |
      | activationDays | -1     |
      | activationDays | -2     |

  Scénario: Ajouter un module à une croisière inexistante retourne une erreur
    Quand j'ajoute un module d'hyperpropulsion valide à la croisière "CROISIERE_INEXISTANTE"
    Alors la réponse a le statut 404
    Et l'erreur retournée est "CRUISE_NOT_FOUND"

  Plan du Scénario: Ajouter un module dont l'identifiant ne respecte pas le format retourne une erreur
    Quand j'ajoute à la croisière le module d'hyperpropulsion "<id>" activé le "2085-01-26" pendant 2 jours
    Alors la réponse a le statut 400
    Et l'erreur retournée est "INVALID_HYPERDRIVE_ID_FORMAT"
    Et la croisière ne contient pas le module d'hyperpropulsion "<id>"

    Exemples:
      | id        |
      | HY--A     |
      | HY-1234-A |
      | HY-77-v   |
      | HY-77-VW  |
      | XY-77-V   |
      | HY77V     |
      | HY-7A-V   |

  Scénario: Ajouter un module dont l'identifiant existe déjà dans la croisière retourne une erreur
    Étant donné le module d'hyperpropulsion "HY-77-V" activé le "2085-01-26" pendant 1 jour a été ajouté à la croisière
    Quand j'ajoute à la croisière le module d'hyperpropulsion "HY-77-V" activé le "2085-01-29" pendant 1 jour
    Alors la réponse a le statut 400
    Et l'erreur retournée est "MODULE_ALREADY_EXISTS"
    Et la croisière contient 1 module d'hyperpropulsion

  Plan du Scénario: Ajouter un module dont l'activation ou la désactivation est hors de la croisière retourne une erreur
    Quand j'ajoute à la croisière le module d'hyperpropulsion "HY-77-V" activé le "<date d'activation>" pendant <jours> jours
    Alors la réponse a le statut 400
    Et l'erreur retournée est "INVALID_ACTIVATION_DATE"
    Et la croisière ne contient pas le module d'hyperpropulsion "HY-77-V"

    Exemples:
      | date d'activation | jours | cas                                           |
      | 2085-01-20        | 2     | activation et désactivation avant le départ   |
      | 2085-01-24        | 2     | activation avant le départ                    |
      | 2085-01-25        | 2     | activation le jour du départ, avant 12:00     |
      | 2085-01-31        | 2     | désactivation après la fin                    |
      | 2085-02-02        | 1     | activation et désactivation après la fin      |
      | 2085-01-24        | 10    | activation avant et désactivation après       |

  Scénario: Ajouter un module dont l'activation et la désactivation sont aux limites de la croisière
    Quand j'ajoute à la croisière le module d'hyperpropulsion "HY-77-V" activé le "2085-01-26" pendant 6 jours
    Alors la réponse a le statut 201
    Et la croisière contient le module d'hyperpropulsion "HY-77-V" avec une puissance de 85, activé du "2085-01-26T01:00" au "2085-02-01T01:00"

  Plan du Scénario: Ajouter un module actif en même temps qu'un autre module retourne une erreur
    Étant donné le module d'hyperpropulsion "HY-77-V" activé le "2085-01-27" pendant 3 jours a été ajouté à la croisière
    Quand j'ajoute à la croisière le module d'hyperpropulsion "HY-88-W" activé le "<date d'activation>" pendant <jours> jours
    Alors la réponse a le statut 400
    Et l'erreur retournée est "MODULE_CONFLICT"
    Et la croisière ne contient pas le module d'hyperpropulsion "HY-88-W"

    Exemples:
      | date d'activation | jours | cas                                         |
      | 2085-01-28        | 1     | entièrement pendant l'autre module          |
      | 2085-01-26        | 2     | désactivation pendant l'autre module        |
      | 2085-01-29        | 2     | activation pendant l'autre module           |
      | 2085-01-27        | 3     | exactement la même période                  |
      | 2085-01-26        | 5     | période qui englobe celle de l'autre module |

  Scénario: Ajouter un module non validé par le système externe de stabilité retourne une erreur
    Quand j'ajoute à la croisière le module d'hyperpropulsion "HY-222-Z" activé le "2085-01-26" pendant 2 jours
    Alors la réponse a le statut 400
    Et l'erreur retournée est "INVALID_HYPERDRIVE_MODULE"
    Et la croisière ne contient pas le module d'hyperpropulsion "HY-222-Z"
