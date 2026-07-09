package com.knowledgeflow.data;
import com.knowledgeflow.model.*; import java.io.*; import java.util.*;
public class KnowledgeBase implements Serializable {
 private static final KnowledgeBase I=new KnowledgeBase(); private final Map<String,Entity> entities=new LinkedHashMap<>(); private final Graph graph=new Graph(); private final Trie trie=new Trie(); private final Map<String,String> users=new HashMap<>();
 private KnowledgeBase(){users.put("admin","admin"); seedDemoData();}
 public static KnowledgeBase getInstance(){return I;} public Map<String,Entity> getEntities(){return Collections.unmodifiableMap(entities);} public Graph getGraph(){return graph;} public Trie getTrie(){return trie;}
 public boolean addEntity(Entity e){if(e==null||e.getId()==null||e.getId().isBlank()||entities.containsKey(e.getId()))return false;entities.put(e.getId(),e);graph.addVertex(e.getId());rebuildTrie();return true;}
 public void deleteEntity(String id){entities.remove(id);graph.removeVertex(id);rebuildTrie();}
 public boolean addRelationship(String s,String t,String r){if(s==null||t==null||r==null||s.equals(t)||!entities.containsKey(s)||!entities.containsKey(t))return false;return graph.addEdge(s,t,r);}
 public boolean removeRelationship(String s,String t,String r){return graph.removeEdge(s,t,r);}
 public boolean authenticate(String u,String p){return p!=null&&p.equals(users.get(u));}
 public boolean registerUser(String u,String p){if(u==null||u.isBlank()||p==null||p.length()<4||users.containsKey(u))return false;users.put(u,p);return true;}
 public void rebuildTrie(){trie.clear();for(Entity e:entities.values()){trie.insert(e.getName());trie.insert(e.getId());}}
 public void clearAllData(){entities.clear();for(String v:new ArrayList<>(graph.getVertices()))graph.removeVertex(v);rebuildTrie();}
 private void seedDemoData(){
  addEntity(new Employee("EMP001","Aarav Sharma","AI engineer focused on production ML systems.","aarav@knowledgeflow.demo","AI & Data","Senior AI Engineer"));
  addEntity(new Employee("EMP002","Meera Iyer","Backend engineer and distributed systems specialist.","meera@knowledgeflow.demo","Platform Engineering","Tech Lead"));
  addEntity(new Employee("EMP003","Rohan Verma","Cloud architect leading modernization programs.","rohan@knowledgeflow.demo","Cloud & DevOps","Cloud Architect"));
  addEntity(new Employee("EMP004","Ananya Rao","Product analyst translating data into decisions.","ananya@knowledgeflow.demo","Product Analytics","Product Analyst"));
  addEntity(new Employee("EMP005","Kabir Singh","Security engineer specializing in zero-trust architecture.","kabir@knowledgeflow.demo","Cybersecurity","Security Engineer"));
  addEntity(new Employee("EMP006","Ishita Nair","UX researcher and design systems contributor.","ishita@knowledgeflow.demo","Experience Design","UX Researcher"));
  addEntity(new Skill("SKL001","Java","Enterprise application development","Programming","Expert")); addEntity(new Skill("SKL002","Machine Learning","Predictive modeling and ML systems","AI/ML","Expert")); addEntity(new Skill("SKL003","Cloud Architecture","Scalable cloud-native systems","Cloud","Intermediate")); addEntity(new Skill("SKL004","Cybersecurity","Threat modeling and secure systems","Security","Expert")); addEntity(new Skill("SKL005","Data Analytics","Business intelligence and insights","Data","Intermediate")); addEntity(new Skill("SKL006","UX Research","User research and usability testing","Design","Expert"));
  addEntity(new Project("PRJ001","Atlas AI Platform","Enterprise knowledge intelligence and recommendation platform.","2026-01-15","2026-11-30","Active")); addEntity(new Project("PRJ002","Nimbus Migration","Cloud modernization of core business services.","2025-09-01","2026-08-15","Active")); addEntity(new Project("PRJ003","Sentinel Zero Trust","Organization-wide zero-trust security rollout.","2025-04-10","2026-03-31","Completed"));
  addEntity(new Document("DOC001","AI Platform Architecture","Architecture decision record for Atlas AI.","PDF","docs/atlas-architecture.pdf")); addEntity(new Document("DOC002","Cloud Migration Playbook","Reusable migration practices and checklists.","PDF","docs/cloud-playbook.pdf")); addEntity(new Document("DOC003","Security Standards 2026","Internal secure engineering standards.","DOCX","docs/security-standards.docx")); addEntity(new Document("DOC004","UX Research Findings","Research synthesis for knowledge discovery workflows.","PDF","docs/ux-research.pdf"));
  link("EMP001","SKL002","HAS_SKILL"); link("EMP001","SKL001","HAS_SKILL"); link("EMP002","SKL001","HAS_SKILL"); link("EMP002","PRJ001","MEMBER_OF"); link("EMP003","SKL003","HAS_SKILL"); link("EMP003","PRJ002","MEMBER_OF"); link("EMP004","SKL005","HAS_SKILL"); link("EMP004","PRJ001","MEMBER_OF"); link("EMP005","SKL004","HAS_SKILL"); link("EMP005","PRJ003","MEMBER_OF"); link("EMP006","SKL006","HAS_SKILL"); link("EMP006","PRJ001","MEMBER_OF"); link("PRJ001","SKL002","USES_TECH"); link("PRJ001","SKL001","USES_TECH"); link("PRJ002","SKL003","USES_TECH"); link("PRJ003","SKL004","USES_TECH"); link("DOC001","PRJ001","REFERS_TO"); link("DOC002","PRJ002","REFERS_TO"); link("DOC003","PRJ003","REFERS_TO"); link("DOC004","PRJ001","REFERS_TO"); rebuildTrie();
 }
 private void link(String a,String b,String r){graph.addEdge(a,b,r);}
}
