package ma.lab2jee.tp15;

import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import graphql.schema.DataFetchingEnvironment;
import java.util.Map;
import org.springframework.graphql.execution.DataFetcherExceptionResolverAdapter;
import org.springframework.stereotype.Component;

@Component
class GestionErreursGraphql extends DataFetcherExceptionResolverAdapter {

    @Override
    protected GraphQLError resolveToSingleError(Throwable erreur, DataFetchingEnvironment environnement) {
        if (!(erreur instanceof BanqueException banque)) {
            return null;
        }
        return GraphqlErrorBuilder.newError(environnement)
                .message(banque.getMessage())
                .errorType(banque.type)
                .extensions(Map.of("code", banque.code))
                .build();
    }
}
