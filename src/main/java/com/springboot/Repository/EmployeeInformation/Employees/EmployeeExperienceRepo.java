package com.springboot.Repository.EmployeeInformation.Employees;

import com.springboot.Model.EmployeeInformation.Employee.EmployeeExperience;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public interface EmployeeExperienceRepo extends JpaRepository<EmployeeExperience,Long> {

    Optional<EmployeeExperience> findByEmployeeId(Long employeeId);

    @Query(nativeQuery = true, value = """
        SELECT exp.id AS id, exp.company_name AS companyName, exp.designation AS designation,
            CASE
                WHEN exp.attachment IS NULL
                     OR TRIM(exp.attachment) = ''
                THEN NULL
                ELSE JSON_UNQUOTE(
                    JSON_EXTRACT(exp.attachment, '$.imageUrl')
                )
            END AS attachmentUrl
        FROM employee_experience exp
        INNER JOIN employees emp ON emp.id = exp.employee_id
        WHERE exp.employee_id = :employeeId AND emp.branch_id = :branchId
        """)
    List<Map<String, Object>> findByEmployeeIdAndBranchId(@Param("employeeId") Long employeeId,@Param("branchId") Long branchId);
}
