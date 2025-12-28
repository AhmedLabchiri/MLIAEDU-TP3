package daotests;

import config.PropertyDrivenConfig;
import dao.IDao;
import metier.IMetier;
import org.junit.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import static org.junit.Assert.assertEquals;

public class OcpSelectionTest {

    @Test
    public void devProfile_choisitDao2_300() {
        AnnotationConfigApplicationContext ctx = new AnnotationConfigApplicationContext();
        ctx.getEnvironment().setActiveProfiles("dev");     // DaoImpl2 (150)
        ctx.register(TestConfig.class);  // Utilise TestConfig au lieu de Presentation2
        ctx.refresh();
        IMetier m = ctx.getBean(IMetier.class);
        assertEquals(300.0, m.calcul(), 1e-6);
        ctx.close();
    }

    @Test
    public void prodProfile_choisitDao_200() {
        AnnotationConfigApplicationContext ctx = new AnnotationConfigApplicationContext();
        ctx.getEnvironment().setActiveProfiles("prod");    // DaoImpl (100)
        ctx.register(TestConfig.class);  // Utilise TestConfig au lieu de Presentation2
        ctx.refresh();
        IMetier m = ctx.getBean(IMetier.class);
        assertEquals(200.0, m.calcul(), 1e-6);
        ctx.close();
    }
    @Test
    public void propertyDrivenTest(){
        // Arrange - Configure la propriété système AVANT de créer le contexte
        System.setProperty("dao.target","daoApi");

        AnnotationConfigApplicationContext ctx = new AnnotationConfigApplicationContext();

        // Important: Configure les propriétés système dans l'environnement Spring
        ctx.getEnvironment().getSystemProperties().put("dao.target", "daoApi");

        // Charge PropertyDrivenConfig ET scanne metier pour avoir MetierImpl
        ctx.register(PropertyDrivenConfig.class);
        ctx.scan("metier");  // Ajoute le scan du package metier
        ctx.refresh();

        // Assert - Vérifie que le bean "selectedDao" est bien DaoApi
        IDao selectedDao = ctx.getBean("selectedDao", IDao.class);
        assertEquals("DaoApi", selectedDao.getClass().getSimpleName());
        assertEquals(220.0, selectedDao.getValue(), 1e-6);  // DaoApi retourne 220.0

        // Vérifie que MetierImpl utilise bien le selectedDao (@Primary)
        IMetier metier = ctx.getBean(IMetier.class);
        assertEquals(440.0, metier.calcul(), 1e-6);  // 220.0 * 2 = 440.0

        // Cleanup
        ctx.close();
        System.clearProperty("dao.target");
    }


}