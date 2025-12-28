# Profils Multiples en Spring - Guide Complet

## ✅ **RÉPONSE COURTE**

**OUI, vous pouvez activer plusieurs profils à la fois !**  
Spring le supporte nativement et cela **NE produit PAS de conflit** si vous gérez correctement les priorités.

---

## 📋 **Comment ça fonctionne**

### 1. **Activer plusieurs profils simultanément**

```java
ctx.getEnvironment().setActiveProfiles("dev", "prod");
```

Spring créera **TOUS** les beans correspondant à **TOUS** les profils actifs.

### 2. **Résoudre les conflits avec @Primary**

Si plusieurs beans du même type (ex: `IDao`) sont disponibles, Spring utilise `@Primary` pour choisir:

```java
@Component("dao2")
@Profile("dev")
@Primary  // ← Ce bean gagne en cas de conflit
public class DaoImpl2 implements IDao { ... }
```

---

## 🎯 **Résultats de la démonstration**

| Test | Profils actifs | Beans disponibles | Bean utilisé | Résultat |
|------|----------------|-------------------|--------------|----------|
| 1 | `dev` | dao2 | DaoImpl2 (@Primary) | 300.0 |
| 2 | `dev`, `prod` | dao, dao2 | DaoImpl2 (@Primary) | 300.0 |
| 3 | `dev`, `prod`, `file` | dao, dao2, daoFile | DaoImpl2 (@Primary) | 300.0 |
| 4 | `prod`, `api` | dao, daoApi | dao (ordre alpha) | 200.0 |
| 5 | `dev`, `prod`, `file`, `api` | tous | DaoImpl2 (@Primary) | 300.0 |

**Observation clé**: Quand `DaoImpl2` (avec `@Primary`) est disponible, il est **toujours** choisi, peu importe combien d'autres beans sont présents.

---

## 📝 **Exemple dans votre code**

### **Présentation2.java**

```java
// Option A: UN profil
ctx.getEnvironment().setActiveProfiles("dev");

// Option B: PLUSIEURS profils (c'est permis!)
ctx.getEnvironment().setActiveProfiles("dev", "prod");
ctx.getEnvironment().setActiveProfiles("dev", "prod", "file");
ctx.getEnvironment().setActiveProfiles("dev", "prod", "file", "api");
```

### **Résultat**

- Si `"dev"` est actif → `DaoImpl2` gagne (grâce à `@Primary`)
- Si seulement `"prod"` est actif → `DaoImpl` est le seul disponible
- Si `"prod"` + `"api"` (sans `@Primary`) → Spring choisit par ordre alphabétique (comportement non déterministe)

---

## ⚠️ **Cas d'erreur: Plusieurs beans sans @Primary**

Si vous activez plusieurs profils et qu'aucun bean n'a `@Primary`:

```java
ctx.getEnvironment().setActiveProfiles("prod", "api");
// DaoImpl (prod) + DaoApi (api) disponibles
// Aucun n'a @Primary
// → Spring peut lancer une exception ou choisir arbitrairement
```

**Solution**: Toujours utiliser `@Primary` sur un bean pour définir la priorité.

---

## 🎓 **Bonnes pratiques**

1. ✅ **Utilisez @Primary** pour le bean par défaut
2. ✅ **Documentez** quels profils peuvent être combinés
3. ✅ **Testez** les combinaisons de profils importantes
4. ❌ **Évitez** de combiner des profils conflictuels sans @Primary
5. ✅ **Nommez clairement** vos profils (dev, prod, test, file, api, etc.)

---

## 🚀 **Commandes pour tester**

### Exécuter Presentation2 (exemple avec profils multiples)
```bash
mvn exec:java
```

### Exécuter la démonstration complète
```bash
mvn compile exec:java -Dexec.mainClass="presentation.DemoMultiProfils"
```

---

## 🎯 **Conclusion**

**Vous pouvez activer autant de profils que vous voulez !**

Spring créera tous les beans des profils actifs, et:
- Si **un seul** bean du type demandé existe → Spring l'utilise
- Si **plusieurs** beans existent et un a `@Primary` → Spring utilise celui avec `@Primary`
- Si **plusieurs** beans existent sans `@Primary` → Comportement imprévisible (erreur possible)

**Recommandation**: Utilisez toujours `@Primary` sur votre bean principal pour éviter les ambiguïtés.

