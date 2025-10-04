/*package com.parkshare.repository;

import com.parkshare.model.ParkingSlot;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ParkingSlotRepository extends MongoRepository<ParkingSlot, String> {

}
*/

package com.parkshare.repository;

import com.parkshare.model.ParkingSlot;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface ParkingSlotRepository extends MongoRepository<ParkingSlot, String> {
    List<ParkingSlot> findByAvailableTrue();
}
