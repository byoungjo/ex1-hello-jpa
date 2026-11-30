package jpa;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;

import java.util.List;

public class JpaMain {
    public static void main(String[] args) {
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("hello-jpa");
        EntityManager em = emf.createEntityManager();
        EntityTransaction transaction = em.getTransaction();

        try {
//            transaction.begin();
//            em.persist(new TestEntity("홍길동", 20));
//            transaction.commit();

            transaction.begin();
            TestEntity target = em.find(TestEntity.class, 2L);
            if (target != null) {
                target.changeName("마구만");
            }
            transaction.commit();

            List<TestEntity> result = em.createQuery("select t from TestEntity t", TestEntity.class)
                    .setFirstResult(2)
                    .setMaxResults(5)
                    .getResultList();
            for (TestEntity t : result) {
                System.out.println(t);
            }

            Long lastId = em.createQuery("select max(t.id) from TestEntity t", Long.class)
                    .getSingleResult();
            System.out.println("마지막 id: " + lastId);
        } catch (RuntimeException e) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            throw e;
        } finally {
            em.close();
            emf.close();
        }
    }
}
