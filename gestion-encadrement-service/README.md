# Gestion Encadrement Service corrigé - UASZ

## Port
```txt
8083
```

## Règle métier corrigée

- L'enseignant qui propose le sujet devient automatiquement **encadreur principal**.
- L'administrateur ne choisit pas l'encadreur principal.
- L'administrateur peut ajouter un **encadreur secondaire**.
- Le sujet doit être `VALIDE`.
- Le sujet doit être choisi par un étudiant.
- Un projet peut avoir un encadreur principal et un ou plusieurs encadreurs secondaires.
- L'encadreur secondaire doit être différent de l'encadreur principal.
- La limitation `nombreMaxProjets` est respectée.

## Créer l'encadreur principal automatiquement

Après validation d'un sujet :

```http
POST http://localhost:8083/api/encadrements/auto-principal/1
Authorization: Bearer TOKEN_ADMIN
```

Ici, `1` est l'id du sujet validé.

## Ajouter un encadreur secondaire

```http
POST http://localhost:8083/api/encadrements/secondaire
Authorization: Bearer TOKEN_ADMIN
```

```json
{
  "sujetId": 1,
  "enseignantSecondaireId": 3
}
```

## Ajouter un suivi par l'enseignant

```http
POST http://localhost:8083/api/encadrements/1/suivis
Authorization: Bearer TOKEN_ENSEIGNANT
```

```json
{
  "titre": "Première séance",
  "commentaire": "Validation du cahier des charges.",
  "avancementPourcentage": 20
}
```
