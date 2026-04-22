package ke.chuka.university.lostfound.data.dao;

import ke.chuka.university.lostfound.domain.Item;
import ke.chuka.university.lostfound.domain.ItemStatus;
import ke.chuka.university.lostfound.domain.ItemType;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object interface for Item entity.
 */
public interface ItemDAO {
    
    Long save(Item item) throws SQLException;
    
    void update(Item item) throws SQLException;
    
    Optional<Item> findById(Long id) throws SQLException;
    
    List<Item> findAll() throws SQLException;
    
    List<Item> findByUserId(Long userId) throws SQLException;
    
    List<Item> findByType(ItemType type) throws SQLException;
    
    List<Item> findByTypeAndStatus(ItemType type, ItemStatus status) throws SQLException;
    
    void delete(Long id) throws SQLException;
}
