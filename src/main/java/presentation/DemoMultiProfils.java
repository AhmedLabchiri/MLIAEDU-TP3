package presentation;

import dao.IDao;
import metier.IMetier;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * Démonstration: Activer PLUSIEURS profils à la fois
 *
 * Spring permet d'activer plusieurs profils simultanément.
 * S'il y a plusieurs beans du même type, utilisez @Primary pour définir la priorité.
 */
@Configuration
@ComponentScan(basePackages = {"dao","metier"})  // Exclusion de "config" pour éviter PropertyDrivenConfig
public class DemoMultiProfils {

    public static void main(String[] args) {
        System.out.println("========== DÉMONSTRATION PROFILS MULTIPLES ==========\n");

        // Test 1: UN SEUL profil
        System.out.println("--- Test 1: Profil unique 'dev' ---");
        testerProfils("dev");

        // Test 2: DEUX profils (dev + prod)
        System.out.println("\n--- Test 2: Profils multiples 'dev' + 'prod' ---");
        testerProfils("dev", "prod");

        // Test 3: TROIS profils (dev + prod + file)
        System.out.println("\n--- Test 3: Profils multiples 'dev' + 'prod' + 'file' ---");
        testerProfils("dev", "prod", "file");

        // Test 4: prod + api (sans @Primary - devrait échouer!)
        System.out.println("\n--- Test 4: Profils 'prod' + 'api' (SANS @Primary → Conflit!) ---");
        try {
            testerProfils("prod", "api");
        } catch (Exception e) {
            System.out.println("❌ ERREUR attendue: " + e.getClass().getSimpleName());
            System.out.println("   Raison: Plusieurs beans IDao sans @Primary → Spring ne sait pas lequel choisir");
        }

        // Test 5: QUATRE profils (tous!)
        System.out.println("\n--- Test 5: TOUS les profils 'dev' + 'prod' + 'file' + 'api' ---");
        testerProfils("dev", "prod", "file", "api");

        System.out.println("\n========== CONCLUSION ==========");
        System.out.println("✅ Vous POUVEZ activer plusieurs profils simultanément");
        System.out.println("✅ @Primary résout les conflits quand plusieurs beans du même type existent");
        System.out.println("❌ Sans @Primary, Spring lance une exception si plusieurs beans sont candidats");
    }

    private static void testerProfils(String... profils) {
        AnnotationConfigApplicationContext ctx = new AnnotationConfigApplicationContext();

        // Activer les profils spécifiés
        ctx.getEnvironment().setActiveProfiles(profils);
        System.out.println("Profils actifs: " + String.join(", ", profils));

        ctx.register(DemoMultiProfils.class);
        ctx.refresh();

        // Afficher tous les beans IDao disponibles
        String[] daoNames = ctx.getBeanNamesForType(IDao.class);
        System.out.println("Beans IDao disponibles: " + String.join(", ", daoNames));

        // Le bean injecté dans MetierImpl
        IMetier metier = ctx.getBean(IMetier.class);
        double resultat = metier.calcul();

        // Identifier quel bean a été utilisé
        String beanUtilise = "";
        if (resultat == 200.0) beanUtilise = "DaoImpl (prod)";
        else if (resultat == 300.0) beanUtilise = "DaoImpl2 (dev) avec @Primary ⭐";
        else if (resultat == 360.0) beanUtilise = "DaoFile (file)";
        else if (resultat == 440.0) beanUtilise = "DaoApi (api)";

        System.out.println("Bean utilisé: " + beanUtilise);
        System.out.println("Résultat: " + resultat);

        ctx.close();
    }
}

