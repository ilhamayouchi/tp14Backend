## LAB 3 – Gestion des relations et persistance des données avec Spring Data JPA, Hibernate et MySQL

## Les tests avec Postman ( Catégories ) : 

<img width="633" height="326" alt="image" src="https://github.com/user-attachments/assets/3ae2c38d-ba5e-41a7-be76-c2283190ca8e" />

<img width="643" height="375" alt="image" src="https://github.com/user-attachments/assets/f544d5be-710b-467f-b258-fd85a93c9cc0" />

<img width="635" height="353" alt="image" src="https://github.com/user-attachments/assets/33fb7548-cf9f-4e68-8e22-2f6cdcea178a" />


## Les tests avec Postman ( Produits ) :

<img width="638" height="343" alt="image" src="https://github.com/user-attachments/assets/1587ff7a-950d-404b-9946-d81086ab60a3" />

<img width="642" height="348" alt="image" src="https://github.com/user-attachments/assets/b85f8a5c-207b-4d7c-9333-49d491c02f5d" />

<img width="644" height="350" alt="image" src="https://github.com/user-attachments/assets/58da1228-2084-48fc-85f7-9830c122806f" />

<img width="641" height="338" alt="image" src="https://github.com/user-attachments/assets/942a55d1-7c09-4305-b24e-5d234212a38b" />

## Les tests avec Postman ( Pagination ) :

<img width="625" height="375" alt="image" src="https://github.com/user-attachments/assets/557ff829-f75b-4b6f-8982-b4eafaa47f03" />

<img width="629" height="350" alt="image" src="https://github.com/user-attachments/assets/a167097f-f65d-4b9c-a208-46c82a773fd1" />


## Les tests avec Postman ( Erreurs ) :

<img width="635" height="310" alt="image" src="https://github.com/user-attachments/assets/03b5fb45-ad95-499b-8b1a-7a23207737d5" />

<img width="629" height="259" alt="image" src="https://github.com/user-attachments/assets/317d2013-dd6f-4a02-865c-6f00d910f371" />

<img width="635" height="305" alt="image" src="https://github.com/user-attachments/assets/14ea982c-6b2d-4548-8bab-4d83bd34bc08" />

## LAB 4 – Spring Security et JWT

| Endpoint | USER | ADMIN |
|---|---|---|
| `/api/auth/register`, `/api/auth/login` | public | public |
| GET produits et catégories | oui | oui |
| POST / PUT / DELETE produits et catégories | non | oui |
| GET commandes | les siennes | toutes |
| POST commande | oui | non |
| DELETE commande | non | oui |

Compte admin de développement : `admin` / `Admin123!` (variables `ADMIN_PASSWORD` et `JWT_SECRET` pour les changer).
Envoyer le token dans l'en-tête `Authorization: Bearer <token>`.
