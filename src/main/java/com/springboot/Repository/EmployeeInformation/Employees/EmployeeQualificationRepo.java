package com.springboot.Repository.EmployeeInformation.Employees;

import com.springboot.Model.EmployeeInformation.Employee.EmployeeQualification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.swing.text.html.Option;
import java.util.List;
import java.util.Map;

@Repository
public interface EmployeeQualificationRepo extends JpaRepository<EmployeeQualification,Long>{

    List<EmployeeQualification> findByEmployeeId(Long employeeId);

    @Query(nativeQuery = true, value = """
            SELECT
                qul.qualification_id AS qualificationId,
                qul.specialization AS specialization,
                qul.board_university AS boardOrUniversity,
                qul.completion_year AS completionYear,
                qul.result_value AS resultValue,
                 CASE WHEN qul.attachment IS NULL OR TRIM(qul.attachment) = ''
                      THEN NULL
                      ELSE JSON_UNQUOTE(
                      JSON_EXTRACT(qul.attachment, '$.imageUrl')
                      )
                 END AS attachmentUrl
            FROM employees_qualification qul
            INNER JOIN employees emp on emp.id = qul.employee_id
            WHERE qul.employee_id = :employeeId and emp.branch_id = :branchId
            """)
    List<Map<String, Object>> findByEmployeeIdAndBranchId(@Param("employeeId") Long employeeId,@Param("branchId") Long branchId);
}
