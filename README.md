-- Hamza El Khatiri --

TaskBoard permet de créer, consulter, modifier et supprimer des taches, affichées en trois colonnes selon leur statut : TODO, DOING ou DONE. 

Le projet suit l'architecture MVC de Jakarta Faces : la servlet FacesServlet recoit les requetes, les pages Facelets (.xhtml) affichent les données et chaque page est liée à un backing bean (TaskListBean, NewTaskBean et DetailTaskBean). 

Les taches sont gérées par TaskRepository, un bean CDI injecté avec @Inject. Il est en @ApplicationScoped donc tous les utilisateurs partagent la meme liste. 
Il n'y a pas de base de donnees : les taches sont lues au démarrage dans WEB-INF/tasks.txt, puis gardées en mémoire. Les saisies sont vérifiées avec Bean Validation (@NotBlank, @Size) et les erreurs s'affichent à coté des champs avec h:message. Après chaque création, modification ou suppression, l'utilisateur est redirigé vers la page d'accueil. L'en-tete et le pied de page sont des fragments communs, inclus dans chaque page avec ui:include.
