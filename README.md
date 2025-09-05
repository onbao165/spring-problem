[2025-09-05] This repo is created to provide code for a spring data jpa bug that I'm facing. However, this is indeed my own mistake.
In my actual project code, I used entity's property for Sort.by() on a native query. This does not work because SpringJPA can't translate properties to actual column names on native queries.
```Java
// SubmissionService
Pageable pageable = PageRequest.of(request.getPageNumber(), request.getPageSize(), Sort.by("createdAt").ascending());
Page<Submission> page = submissionRepo.findByUserIdNative(userId, pageable);
// SubmissionRepo
@Query(value = "SELECT * FROM submissions WHERE user_id = :userId AND is_deleted = false",
  countQuery = "SELECT COUNT(*) FROM submissions WHERE user_id = :userId AND is_deleted = false",
  nativeQuery = true)
Page<Submission> findByUserIdNative(@Param("userId") UUID userId, Pageable pageable);
```
This is the error:
```Bash
[http-nio-8080-exec-2] DEBUG org.hibernate.SQL - SELECT * FROM submissions WHERE user_id = ? order by createdAt asc limit ?
[http-nio-8080-exec-2] WARN  o.h.e.jdbc.spi.SqlExceptionHelper - SQL Error: 1054, SQLState: 42S22
[http-nio-8080-exec-2] ERROR o.h.e.jdbc.spi.SqlExceptionHelper - Unknown column 'createdAt' in 'order clause'
```
So the fix is to be consistent on the type of query. In my case, if native query is used, I need to treat them separately and carefully to not mess with other generated queries.
