import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { App } from './app';

describe('App', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [provideRouter([])],
    }).compileComponents();
  });

  it('should create the app', () => {
    const fixture = TestBed.createComponent(App);
    expect(fixture.componentInstance).toBeTruthy();
  });

  it('should show the game title', async () => {
    const fixture = TestBed.createComponent(App);
    await fixture.whenStable();
    const pageElement = fixture.nativeElement as HTMLElement;
    expect(pageElement.querySelector('h1')?.textContent).toContain('Labyrinth of Alexandria');
  });
});
