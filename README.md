\# 🎓 Gestion Encadrement Service - UASZ



\## 📖 Description

Microservice de gestion des encadrements dans une plateforme académique basée sur une architecture microservices.



Ce service permet :

\- l’affectation des encadreurs

\- le suivi des projets

\- la gestion des quotas enseignants



\---



\## 🏗️ Architecture



Projet basé sur :

\- Spring Boot

\- Spring Security (JWT)

\- JPA / Hibernate

\- MySQL



\---



\## ⚙️ Fonctionnalités



\### 🔹 Encadrement

\- Affectation encadreur principal (automatique)

\- Ajout encadreur secondaire

\- Respect du quota d’encadrement



\### 🔹 Suivi des projets

\- Ajout de suivi par enseignant

\- Pourcentage d’avancement

\- Historique des suivis



\---



\## 🔐 Sécurité

\- Authentification JWT

\- Rôles :

&#x20; - ADMINISTRATEUR

&#x20; - ENSEIGNANT

&#x20; - ETUDIANT



\---



\## 🌐 API Endpoints



\### Encadrements

\- `POST /api/encadrements/auto-principal/{sujetId}`

\- `POST /api/encadrements/secondaire`

\- `GET /api/encadrements`

\- `GET /api/encadrements/enseignant/{id}`



\### Suivi

\- `POST /api/suivis`

\- `GET /api/suivis/encadrement/{id}`



\---



\## 🚀 Lancement du projet



```bash

mvn spring-boot:run

