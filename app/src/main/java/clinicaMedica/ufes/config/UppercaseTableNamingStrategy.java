package clinicaMedica.ufes.config;

import java.util.Locale;
import org.hibernate.boot.model.naming.Identifier;
import org.hibernate.boot.model.naming.PhysicalNamingStrategyStandardImpl;
import org.hibernate.engine.jdbc.env.spi.JdbcEnvironment;

public class UppercaseTableNamingStrategy
        extends PhysicalNamingStrategyStandardImpl {

    @Override
    public Identifier toPhysicalTableName(
            Identifier name,
            JdbcEnvironment context) {

        if (name == null) {
            return null;
        }

        return Identifier.toIdentifier(
                name.getText().toUpperCase(Locale.ROOT),
                name.isQuoted()
        );
    }
}
