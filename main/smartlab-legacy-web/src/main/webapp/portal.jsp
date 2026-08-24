<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head><title>Smart Lab Walk-In Kiosk</title></head>
<body>
<h1>Walk-In Resource Booking</h1>
<p>${param.message}</p>
<p>${error}</p>
<form method="post" action="walk-in">
    <label>Resource UUID <input name="resourceId" required></label><br>
    <label>Student JWT <input name="accessToken" required></label><br>
    <label>Start UTC <input name="startsAt" placeholder="2026-08-02T09:00:00Z" required></label><br>
    <label>End UTC <input name="endsAt" placeholder="2026-08-02T10:00:00Z" required></label><br>
    <label>Priority <select name="priorityClass"><option>STUDENT_PROJECT</option><option>SELF_STUDY</option><option>RESEARCH</option><option>LIVE_CLASS_DEMO</option></select></label><br>
    <label>Purpose <input name="purpose" required></label><br>
    <button type="submit">Submit booking request</button>
</form>
<p><a href="jdbc-occupancy">Read-only JDBC occupancy report</a></p>
</body>
</html>
