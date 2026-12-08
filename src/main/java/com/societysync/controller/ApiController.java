package com.societysync.controller;
import com.societysync.model.*;
import com.societysync.repo.*;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.*; import java.time.*;
@RestController @RequestMapping("/api")
public class ApiController {
 private final BuildingRepo buildings; private final FlatRepo flats; private final UserRepo users;
 private final BillRepo bills; private final PaymentRepo payments; private final ComplaintRepo complaints;
 private final NoticeRepo notices; private final VisitorRepo visitors;
 public ApiController(BuildingRepo b,FlatRepo f,UserRepo u,BillRepo mb,PaymentRepo p,ComplaintRepo c,NoticeRepo n,VisitorRepo v){buildings=b;flats=f;users=u;bills=mb;payments=p;complaints=c;notices=n;visitors=v;}
 private AppUser current(Authentication a){return users.findByEmail(a.getName()).orElseThrow();}
 private void require(Authentication a,Role... roles){Role r=current(a).role;for(Role allowed:roles)if(r==allowed)return;throw new org.springframework.web.server.ResponseStatusException(HttpStatus.FORBIDDEN,"You do not have permission for this action");}
 @GetMapping("/me") public Map<String,Object> me(Authentication a){AppUser u=current(a);return Map.of("id",u.id,"name",u.name,"email",u.email,"role",u.role,"phone",u.phone==null?"":u.phone);}
 @GetMapping("/dashboard") public Map<String,Object> dashboard(){return Map.of("buildings",buildings.count(),"flats",flats.count(),"residents",users.findAll().stream().filter(x->x.role==Role.RESIDENT).count(),"bills",bills.count(),"unpaidBills",bills.findByStatus("UNPAID").size(),"complaints",complaints.count(),"visitors",visitors.count());}
 @GetMapping("/buildings") public List<Building> getBuildings(){return buildings.findAll();}
 @PostMapping("/buildings") public Building addBuilding(@RequestBody Building b,Authentication a){require(a,Role.ADMIN);return buildings.save(b);}
 @GetMapping("/flats") public List<Flat> getFlats(){return flats.findAll();}
 @PostMapping("/flats") public Flat addFlat(@RequestBody Map<String,String>b,Authentication a){require(a,Role.ADMIN);Flat f=new Flat();f.building=buildings.findById(Long.valueOf(b.get("buildingId"))).orElseThrow();f.flatNumber=b.get("flatNumber");f.floorNumber=Integer.valueOf(b.getOrDefault("floorNumber","0"));f.monthlyMaintenance=Double.valueOf(b.getOrDefault("monthlyMaintenance","0"));return flats.save(f);}
 @GetMapping("/residents") public List<Map<String,Object>> residents(){return users.findAll().stream().filter(u->u.role==Role.RESIDENT).map(u->Map.<String,Object>of("id",u.id,"name",u.name,"email",u.email,"phone",u.phone==null?"":u.phone,"role",u.role)).toList();}
 @GetMapping("/bills") public List<MaintenanceBill> getBills(Authentication a){if(current(a).role==Role.RESIDENT)return bills.findAll();return bills.findAll();}
 @PostMapping("/bills/generate") public Map<String,Object> generate(@RequestBody Map<String,String>b,Authentication a){require(a,Role.ADMIN);String month=b.getOrDefault("month",YearMonth.now().toString());LocalDate due=LocalDate.parse(b.getOrDefault("dueDate",LocalDate.now().plusDays(15).toString()));int count=0;for(Flat f:flats.findAll()){boolean exists=bills.findAll().stream().anyMatch(x->x.flat.id.equals(f.id)&&month.equals(x.billMonth));if(!exists){MaintenanceBill x=new MaintenanceBill();x.flat=f;x.billMonth=month;x.amount=f.monthlyMaintenance==null?0:f.monthlyMaintenance;x.dueDate=due;bills.save(x);count++;}}return Map.of("message","Bills generated","count",count);}
 @PostMapping("/payments") public ResponseEntity<?> pay(@RequestBody Map<String,String>b,Authentication a){require(a,Role.ADMIN,Role.RESIDENT);MaintenanceBill bill=bills.findById(Long.valueOf(b.get("billId"))).orElseThrow();if("PAID".equals(bill.status))return ResponseEntity.badRequest().body(Map.of("message","Bill is already paid"));Payment p=new Payment();p.bill=bill;p.amount=bill.amount;p.mode=b.getOrDefault("mode","UPI");p.reference="DEMO-"+System.currentTimeMillis();payments.save(p);bill.status="PAID";bills.save(bill);return ResponseEntity.ok(Map.of("message","Payment recorded","reference",p.reference));}
 @GetMapping("/payments") public List<Payment> getPayments(){return payments.findAll();}
 @GetMapping("/complaints") public List<Complaint> getComplaints(Authentication a){AppUser u=current(a);if(u.role==Role.RESIDENT)return complaints.findByResidentId(u.id);if(u.role==Role.MAINTENANCE)return complaints.findByAssignedToId(u.id);return complaints.findAll();}
 @PostMapping("/complaints") public Complaint addComplaint(@RequestBody Complaint c,Authentication a){c.id=null;c.resident=current(a);c.status="SUBMITTED";c.createdAt=LocalDateTime.now();return complaints.save(c);}
 @PutMapping("/complaints/{id}/assign") public Complaint assign(@PathVariable Long id,@RequestBody Map<String,String>b,Authentication a){require(a,Role.ADMIN);Complaint c=complaints.findById(id).orElseThrow();AppUser s=users.findById(Long.valueOf(b.get("staffId"))).orElseThrow();if(s.role!=Role.MAINTENANCE)throw new IllegalArgumentException("Selected user is not maintenance staff");c.assignedTo=s;c.status="ASSIGNED";return complaints.save(c);}
 @PutMapping("/complaints/{id}/status") public Complaint status(@PathVariable Long id,@RequestBody Map<String,String>b,Authentication a){require(a,Role.ADMIN,Role.MAINTENANCE);Complaint c=complaints.findById(id).orElseThrow();c.status=b.get("status");c.resolutionRemarks=b.getOrDefault("remarks","");return complaints.save(c);}
 @GetMapping("/staff") public List<Map<String,Object>> staff(){return users.findAll().stream().filter(u->u.role==Role.MAINTENANCE||u.role==Role.SECURITY).map(u->Map.<String,Object>of("id",u.id,"name",u.name,"email",u.email,"role",u.role)).toList();}
 @GetMapping("/notices") public List<Notice> getNotices(){return notices.findAll();}
 @PostMapping("/notices") public Notice addNotice(@RequestBody Notice n,Authentication a){require(a,Role.ADMIN);n.id=null;n.createdAt=LocalDateTime.now();return notices.save(n);}
 @DeleteMapping("/notices/{id}") public void deleteNotice(@PathVariable Long id,Authentication a){require(a,Role.ADMIN);notices.deleteById(id);}
 @GetMapping("/visitors") public List<Visitor> getVisitors(){return visitors.findAll();}
 @PostMapping("/visitors") public Visitor addVisitor(@RequestBody Map<String,String>b,Authentication a){require(a,Role.ADMIN,Role.SECURITY);Visitor v=new Visitor();v.visitorName=b.get("visitorName");v.phone=b.get("phone");v.purpose=b.get("purpose");v.flat=flats.findById(Long.valueOf(b.get("flatId"))).orElseThrow();v.entryTime=LocalDateTime.now();return visitors.save(v);}
 @PutMapping("/visitors/{id}/exit") public Visitor exit(@PathVariable Long id,Authentication a){require(a,Role.ADMIN,Role.SECURITY);Visitor v=visitors.findById(id).orElseThrow();v.exitTime=LocalDateTime.now();return visitors.save(v);}
}
