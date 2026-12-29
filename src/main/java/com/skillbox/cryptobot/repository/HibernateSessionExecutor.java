package com.skillbox.cryptobot.repository;

import java.util.function.Function;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.stereotype.Component;

/**
 * Выполняет действия с базой данных в отдельной сессии Hibernate и транзакции.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class HibernateSessionExecutor {

    private final SessionFactory sessionFactory;

    /**
     * Открывает сессию, выполняет переданное действие в транзакции и закрывает сессию.
     *
     * @param action действие над сессией
     * @param <T>    тип результата
     * @return результат действия
     */
    public <T> T inTransaction(Function<Session, T> action) {
        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                T result = action.apply(session);
                transaction.commit();
                return result;
            } catch (RuntimeException e) {
                rollback(transaction, e);
                throw e;
            }
        }
    }

    private void rollback(Transaction transaction, RuntimeException cause) {
        try {
            transaction.rollback();
        } catch (RuntimeException rollbackException) {
            cause.addSuppressed(rollbackException);
            log.error("Не удалось откатить транзакцию", rollbackException);
        }
    }
}
