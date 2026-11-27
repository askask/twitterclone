import {Component, input, Input} from '@angular/core';
import {PostView} from '../../../api';

@Component({
  imports: [],
  selector: 'app-post',
  templateUrl: './post.component.html',
})
export class PostComponent {
   post = input.required<PostView>();
}
