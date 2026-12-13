import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Hud } from './hud';

describe('Hud', () => {
  let fixture: ComponentFixture<Hud>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({ imports: [Hud] }).compileComponents();
    fixture = TestBed.createComponent(Hud);
    fixture.componentRef.setInput('hudInfo', {
      lives: 2,
      heroPosition: { row: 4, column: 7 },
      turnNumber: 12,
      gemsCollected: 3,
      levelName: 'MEDIUM',
      compassBearingDegrees: 90,
    });
    await fixture.whenStable();
    fixture.componentRef.setInput('elapsedSeconds', 42);
    await fixture.whenStable();
  });

  it('shows the values sent by the server', () => {
    const hudText = (fixture.nativeElement as HTMLElement).textContent;
    expect(hudText).toContain('Lives: 2');
    expect(hudText).toContain('Turn: 12');
    expect(hudText).toContain('Gems: 3');
    expect(hudText).toContain('Level: MEDIUM');
    expect(hudText).toContain('Time: 42s');
  });

  it('rotates the compass arrow by the bearing from the server', () => {
    const arrowElement = (fixture.nativeElement as HTMLElement).querySelector('.compass-arrow') as HTMLElement;
    expect(arrowElement.style.transform).toBe('rotate(90deg)');
  });
});
