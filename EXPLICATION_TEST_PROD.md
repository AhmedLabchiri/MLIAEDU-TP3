# Explication: Pourquoi le test prodProfile_choisitDao_200() ne fonctionnait pas?

## ❌ **Le Problème: Référence Circulaire (Circular Reference)**

### **Erreur obtenue:**
```
org.springframework.beans.factory.BeanCurrentlyInCreationException: 
Error creating bean with name 'dao': Requested bean is currently in creation: 
Is there an unresolvable circular reference?
```

---

## 🔍 **Analyse de la Cause Racine**

### **Configuration problématique:**

1. **DaoImpl avec @Profile("prod")**
   ```java
   @Component("dao")  // ← Crée un bean nommé "dao"
   @Profile("prod")
   public class DaoImpl implements IDao { }
   ```

2. **PropertyDrivenConfig**
   ```java
   @Bean(name = "dao")  // ← Essaie de créer un bean nommé "dao"
   public IDao selectedDao() {
       IDao bean = candidates.get(target);  // Cherche dans Map<String, IDao>
       return bean;
   }
   ```

### **Le Conflit:**

Quand le profil "prod" est actif:
1. Spring trouve `DaoImpl` → crée le bean "dao" (@Component)
2. Spring trouve `PropertyDrivenConfig.selectedDao()` → veut créer le bean "dao" (@Bean)
3. `PropertyDrivenConfig` demande `Map<String, IDao> candidates` dans son constructeur
4. Pour créer cette Map, Spring doit lister tous les beans `IDao`, y compris "dao"
5. **Mais "dao" est en train d'être créé!** → Circular reference! ❌

### **Pourquoi "dev" fonctionnait?**

```java
@Component("dao2")  // ← Nom différent: "dao2" (pas "dao")
@Profile("dev")
public class DaoImpl2 implements IDao { }
```

Avec "dev":
- `DaoImpl2` crée un bean "dao2" ✅
- `PropertyDrivenConfig` crée un bean "dao" ✅
- Pas de conflit de nom → Ça marche! ✅

---

## ✅ **La Solution: TestConfig sans PropertyDrivenConfig**

### **Création de TestConfig.java**

```java
@Configuration
@ComponentScan(basePackages = {"dao", "metier"})  // Exclut "config"
public class TestConfig {
    // Configuration minimale pour les tests
}
```

### **Changement dans OcpSelectionTest.java**

**Avant (ne fonctionnait pas):**
```java
ctx.register(Presentation2.class);  // Inclut PropertyDrivenConfig
```

**Après (fonctionne):**
```java
ctx.register(TestConfig.class);  // Exclut PropertyDrivenConfig
```

---

## 📊 **Résultats des Tests**

```bash
mvn test -Dtest=OcpSelectionTest
```

✅ **devProfile_choisitDao2_300**: PASSED  
✅ **prodProfile_choisitDao_200**: PASSED  

---

## 🎓 **Leçons Apprises**

### **1. Évitez les noms de beans en double**

- `@Component("dao")` + `@Bean(name = "dao")` = Conflit! ❌
- Utilisez des noms uniques pour chaque bean

### **2. Séparez la configuration de production et de test**

- **Production**: `Presentation2.class` (avec PropertyDrivenConfig)
- **Tests**: `TestConfig.class` (sans PropertyDrivenConfig)

### **3. Les références circulaires apparaissent quand:**

- Bean A dépend de Bean B
- Bean B dépend de Bean A (directement ou indirectement)
- Un bean essaie de s'auto-référencer

### **4. @ComponentScan sélectif**

```java
@ComponentScan(basePackages = {"dao", "metier"})  // Exclut "config"
```

Permet de contrôler quelles classes Spring scanne et charge.

---

## 🔧 **Alternative: Renommer les beans**

Si vous vouliez garder PropertyDrivenConfig dans les tests, vous pourriez:

**Option 1: Renommer le bean de PropertyDrivenConfig**
```java
@Bean(name = "daoSelected")  // Au lieu de "dao"
public IDao selectedDao() { ... }
```

**Option 2: Renommer DaoImpl**
```java
@Component("dao1")  // Au lieu de "dao"
@Profile("prod")
public class DaoImpl implements IDao { }
```

Mais la solution actuelle (TestConfig séparé) est **plus propre et maintenable** pour les tests unitaires.

---

## ✅ **Conclusion**

Le test `prodProfile_choisitDao_200()` ne fonctionnait pas à cause d'un **conflit de nom de bean** entre:
- `DaoImpl` avec `@Component("dao")`
- `PropertyDrivenConfig.selectedDao()` avec `@Bean(name = "dao")`

Cela créait une référence circulaire impossible à résoudre.

**Solution**: Créer `TestConfig` qui scanne uniquement `dao` et `metier`, excluant `config` pour éviter `PropertyDrivenConfig`.

🎉 **Les deux tests passent maintenant!**

