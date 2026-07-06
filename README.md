# Compte Rendu : TP 1 - Inversion de Contrôle (IoC) & Injection de Dépendances (DI)

Ce projet est un TP pratique portant sur l'Inversion de Contrôle (IoC) et l'Injection de Dépendances (DI). Il est composé de deux parties principales :
1. **Partie 1 :** Mise en œuvre de l'IoC et de l'injection de dépendances (statique, dynamique via réflexion, Spring XML et Spring Annotations).
2. **Partie 2 :** Conception et développement d'un mini-framework d'IoC similaire à Spring, supportant la configuration XML (via JAXB) et les annotations, ainsi que l'injection par constructeur, par setter et par attribut (directement au niveau du champ).

---

## Structure du Projet
```text
.
├── pom.xml                         # Configuration Maven (Spring, JAXB)
├── config.txt                      # Fichier de config pour l'instanciation dynamique
├── src
│   ├── main
│   │   ├── java
│   │   │   ├── dao                 # Couche DAO (Interfaces & Implémentations)
│   │   │   │   ├── IDao.java
│   │   │   │   ├── DaoImpl.java
│   │   │   │   ├── DaoImplV2.java
│   │   │   │   ├── DaoImplCustom.java
│   │   │   │   ├── MyAnnotatedDao.java
│   │   │   │   └── MyAnnotatedDaoV2.java
│   │   │   ├── metier              # Couche Métier (Interfaces & Implémentations)
│   │   │   │   ├── IMetier.java
│   │   │   │   ├── MetierImpl.java
│   │   │   │   ├── MetierImplConstructor.java
│   │   │   │   ├── MetierImplField.java
│   │   │   │   ├── MyAnnotatedMetierConstructor.java
│   │   │   │   ├── MyAnnotatedMetierField.java
│   │   │   │   └── MyAnnotatedMetierSetter.java
│   │   │   ├── framework           # Notre Mini-Framework IoC
│   │   │   │   ├── annotations     # Annotations personnalisées (@MyComponent, @MyAutowired, @MyQualifier)
│   │   │   │   │   ├── MyAutowired.java
│   │   │   │   │   ├── MyComponent.java
│   │   │   │   │   └── MyQualifier.java
│   │   │   │   ├── xml             # Modèles JAXB pour le parsing XML
│   │   │   │   │   ├── BeansXml.java
│   │   │   │   │   ├── BeanXml.java
│   │   │   │   │   ├── PropertyXml.java
│   │   │   │   │   └── ConstructorArgXml.java
│   │   │   │   ├── MyApplicationContext.java
│   │   │   │   ├── MyAbstractApplicationContext.java
│   │   │   │   ├── MyXmlXmlApplicationContext.java
│   │   │   │   └── MyAnnotationConfigApplicationContext.java
│   │   │   └── pres                # Classes de Présentation / Tests
│   │   │       ├── Pres1.java                  # Instanciation statique
│   │   │       ├── Pres2.java                  # Instanciation dynamique (config.txt)
│   │   │       ├── PresSpringXML.java           # Spring IoC (XML)
│   │   │       ├── PresSpringAnnotations.java   # Spring IoC (Annotations)
│   │   │       └── PresCustomFramework.java     # Test de notre propre Framework IoC
│   │   └── resources
│   │       ├── config.xml          # Configuration Spring XML
│   │       └── custom-config.xml   # Configuration XML pour notre mini-framework
```

---

## Partie 1 : Exemple d'Inversion de Contrôle et Couplage Faible

L'objectif de cette partie est de découpler la logique métier (`MetierImpl`) de la récupération des données (`DaoImpl`) en utilisant l'interface `IDao`.

### 1. Définition des Interfaces et Implémentations
- **`IDao` :**
  ```java
  public interface IDao {
      double getData();
  }
  ```
- **`IMetier` :**
  ```java
  public interface IMetier {
      double calcul();
  }
  ```
- **`MetierImpl` (Couplage Faible) :**
  La classe dépend de l'interface `IDao` et non de son implémentation directe. L'injection s'effectue via un constructeur ou un setter.

### 2. Injection des Dépendances
#### a. Injection Statique (Instanciation Directe)
Dans [Pres1](file:///home/bouaik/Desktop/spring/TP1/src/main/java/pres/Pres1.java), nous instancions manuellement les implémentations et faisons l'injection via le setter :
```java
DaoImpl dao = new DaoImpl();
MetierImpl metier = new MetierImpl();
metier.setDao(dao);
```

#### b. Injection Dynamique (Réflexion Java)
Dans [Pres2](file:///home/bouaik/Desktop/spring/TP1/src/main/java/pres/Pres2.java), nous lisons les noms des classes depuis le fichier `config.txt`, puis nous les chargeons et les instancions dynamiquement à l'aide de l'API Reflection de Java :
```java
Scanner scanner = new Scanner(new File("config.txt"));
Class<?> cDao = Class.forName(scanner.nextLine().trim());
IDao dao = (IDao) cDao.getDeclaredConstructor().newInstance();

Class<?> cMetier = Class.forName(scanner.nextLine().trim());
IMetier metier = (IMetier) cMetier.getDeclaredConstructor().newInstance();

Method method = cMetier.getMethod("setDao", IDao.class);
method.invoke(metier, dao);
```

#### c. Injection via le Framework Spring (XML)
Nous déclarons les beans et leurs dépendances dans [config.xml](file:///home/bouaik/Desktop/spring/TP1/src/main/resources/config.xml) :
```xml
<bean id="dao" class="dao.DaoImpl"/>
<bean id="metier" class="metier.MetierImpl">
    <property name="dao" ref="dao"/>
</bean>
```
Puis nous chargeons le contexte dans [PresSpringXML](file:///home/bouaik/Desktop/spring/TP1/src/main/java/pres/PresSpringXML.java).

#### d. Injection via le Framework Spring (Annotations)
Nous annotons les implémentations avec `@Component` et injectons les dépendances à l'aide de `@Autowired` et `@Qualifier` (ex. `@Qualifier("dao")`), puis nous scannons les packages dans [PresSpringAnnotations](file:///home/bouaik/Desktop/spring/TP1/src/main/java/pres/PresSpringAnnotations.java).

---

## Partie 2 : Développement d'un Mini-Framework d'Injection de Dépendances

Nous avons développé notre propre Framework d'IoC / DI similaire à Spring Core.

### 1. Les Annotations Personnalisées
- **`@MyComponent` :** Utilisé pour marquer une classe comme composant géré par le conteneur.
- **`@MyAutowired` :** Utilisé pour spécifier un point d'injection (constructeur, setter ou attribut direct).
- **`@MyQualifier` :** Utilisé pour lever l'ambiguïté en spécifiant le nom du bean exact à injecter.

### 2. Version XML (Mapping Objet-XML via JAXB)
Le conteneur lit un fichier XML de configuration structuré avec des balises `<bean>`, `<property>` et `<constructor-arg>`. JAXB désérialise le fichier dans les classes du package `framework.xml` (`BeansXml`, `BeanXml`, etc.).

#### Fonctionnalités supportées dans la version XML :
1. **Injection par Constructeur :**
   Grâce à `<constructor-arg ref="..." />` ou `<constructor-arg value="..." />`. Le framework résout récursivement les dépendances référencées, trouve le constructeur le plus approprié via réflexion, effectue le transtypage des valeurs si nécessaire, puis instancie le composant.
2. **Injection par Setter :**
   Si une balise `<property name="X" ...>` est définie, le framework recherche une méthode `setX(...)`. Si elle existe, il l'invoque.
3. **Injection par Champ / Attribut (Accès Direct) :**
   Si aucun setter n'est trouvé pour la propriété déclarée, le conteneur recherche l'attribut privé `X` de la classe (ou de ses superclasses), le rend accessible via `field.setAccessible(true)` et y injecte la dépendance directement.

### 3. Version Annotations (Scrutin de Package)
`MyAnnotationConfigApplicationContext` scanne récursivement un ou plusieurs packages du classpath pour trouver les classes annotées par `@MyComponent`.
- **Injection par Constructeur :** Si un constructeur est annoté avec `@MyAutowired`, ses paramètres sont résolus (par type ou par ID via `@MyQualifier`).
- **Injection par Attribut :** Tous les champs annotés `@MyAutowired` sont injectés en utilisant `field.set(instance, dependency)`.
- **Injection par Méthode / Setter :** Toutes les méthodes/setters annotées `@MyAutowired` sont invoquées avec les beans correspondants.

---

## Compilation et Exécution des Tests

### 1. Compilation du Projet
Pour compiler le projet et télécharger toutes les dépendances (Spring, JAXB) :
```bash
mvn clean compile
```

### 2. Exécuter les exemples Spring (Partie 1)
```bash
# Spring XML
mvn exec:java -Dexec.mainClass="pres.PresSpringXML"

# Spring Annotations
mvn exec:java -Dexec.mainClass="pres.PresSpringAnnotations"
```

### 3. Exécuter le Mini-Framework d'IoC (Partie 2)
```bash
mvn exec:java -Dexec.mainClass="pres.PresCustomFramework"
```

### Résultats Obtenus en Console (Mini-Framework)
```text
==================================================
TESTING MINI IOC FRAMEWORK - XML CONFIGURATION
==================================================
Version Custom (Mini Framework)
Résultat (XML Setter Injection) = 270.0
Version Base de données
Résultat (XML Constructor Injection) = 47.0
Version Custom (Mini Framework)
Résultat (XML Field Injection) = 150.0

==================================================
TESTING MINI IOC FRAMEWORK - ANNOTATION CONFIGURATION
==================================================
MyAnnotatedDao (Mini Framework Annotations)
Résultat (Annotation Field Injection) = 31.5
MyAnnotatedDaoV2 (Mini Framework Annotations)
Résultat (Annotation Constructor Injection) = 41.0
MyAnnotatedDaoV2 (Mini Framework Annotations)
Résultat (Annotation Setter Injection) = 82.0
```

---

## Auteurs et Livrables
- **Livrable :** Le lien vers le dépôt GitHub public.
- **Rapport :** Inclus dans ce fichier `README.md`.
