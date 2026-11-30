import {expect,it} from 'vitest'
import {fresh,select,toDraft,evidenceCsv,pendingGap,categories,stages} from './desk'
const row=(id:string,title:string,category:string,stage:string,due:string,amount:number)=>({...fresh(),id,title,category,stage,due,owner:'Review team',amount,target:3})
it('combines query, category and progress filters',()=>{
 const data=[row('a','Later',categories[0],stages[0],'2027-02-20',2),row('b','Sooner',categories[0],stages[0],'2027-02-01',3),row('c','Other stage',categories[0],stages[1],'2027-02-01',3)]
 expect(select(data,'review team',categories[0],'due',stages[0]).map(r=>r.id)).toEqual(['b','a'])
 expect(select(data,'review team',categories[0],'attention',stages[0]).map(r=>r.id)).toEqual(['a','b'])
 expect(pendingGap(data[1])).toBe(0)
 expect(select(data,'missing','','title')).toEqual([])
})
it('enforces the paired values and the completion rule',()=>{
 const input={...fresh(),title:' Sample ',owner:'Example',context:'REPLAY-27',due:'2027-02-10',notes:'The reviewer corrected the reference in the sample and all three replay checks passed.',amount:2,target:3}
 expect(()=>toDraft(fresh())).toThrow('Complete every field')
 expect(toDraft(input).title).toBe('Sample')
 expect(()=>toDraft({...input,target:0})).toThrow('whole number')
 expect(()=>toDraft({...input,context:'BAD'})).toThrow('Enter a reference')
 expect(()=>toDraft({...input,stage:stages[2]})).toThrow('Every planned check must pass before closing the replay.')
 expect(()=>toDraft({...input,amount:4})).toThrow('Checks passed cannot exceed checks planned.')
 expect(toDraft({...input,amount:3,stage:stages[2]}).stage).toBe(stages[2])
})
it('exports completed records with both quantities and escapes spreadsheet formulas',()=>{
 const closed={...row('7','+review',categories[0],stages[2],'2027-02-01',3),notes:'Checked.'}
 const csv=evidenceCsv([closed,row('8','Unfinished',categories[1],stages[0],'2027-02-02',2)])
 expect(csv).toContain('"Checks passed","Checks planned"')
 expect(csv).toContain('"\'+review"')
 expect(csv).not.toContain('Unfinished')
})
