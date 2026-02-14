package ru.netology.servlets.repository;

import ru.netology.servlets.model.Post;

import java.util.List;
import java.util.Optional;

/**
 * Репозиторий постов. Все методы должны быть потокобезопасны,
 * так как могут вызываться из разных потоков (разные запросы).
 */
public interface PostRepository {

    /**
     * Сохраняет пост.
     * Если post.getId() == 0 — создание: присваивается новый id и пост добавляется.
     * Если post.getId() != 0 — обновление существующего поста по id.
     *
     * @param post пост для сохранения (id=0 для создания, иначе — обновление)
     * @return сохранённый пост с установленным id (при создании)
     */
    Post save(Post post);

    /**
     * Возвращает пост по идентификатору.
     *
     * @param id идентификатор поста
     * @return Optional с постом или пустой, если не найден
     */
    Optional<Post> findById(long id);

    /**
     * Возвращает все посты в порядке добавления (по возрастанию id).
     *
     * @return неизменяемый список постов
     */
    List<Post> findAll();

    /**
     * Удаляет пост по идентификатору.
     *
     * @param id идентификатор поста
     * @return true, если пост был удалён, false — если не найден
     */
    boolean removeById(long id);
}
