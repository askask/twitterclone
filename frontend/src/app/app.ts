import {Component, inject, OnInit, signal} from '@angular/core';
import {RouterOutlet} from '@angular/router';
import {PostComponent} from './components/post/post.component';
import {PostControllerService, PostView} from '../api';
import {HttpErrorResponse} from '@angular/common/http';
import {AuthService} from './auth/auth.service';

@Component({
  imports: [RouterOutlet, PostComponent],
  selector: 'app-root',
  styleUrl: './app.css',
  templateUrl: './app.html',
})
export class App implements OnInit {
  postService = inject(PostControllerService)
  authService = inject(AuthService)

  protected posts: PostView[] = [];
  protected loading = signal(true);
  protected errorMsg = signal("");
  protected showLoadingButton = signal(true);

  ngOnInit(): void {
    this.postService.getLatestPosts().subscribe({
      next: (res) => {
        if (res.length === 0) {
          this.showLoadingButton.set(false);
        }
        this.posts = res;
        this.loading.set(false);
      },
      error: (err: HttpErrorResponse) => {
        this.errorMsg.set("Posts could not be loaded");
      },
    })
  }

  loadMorePosts() {
    let lastPostId: number | undefined;
    if (this.posts.length > 0) {
      lastPostId = this.posts[this.posts.length - 1].id
    }
    if (lastPostId) {
      this.loading.set(true)
      this.postService.getPostsBeforeId(lastPostId).subscribe({
        next: (res) => {
          if (res.length === 0) {
            this.showLoadingButton.set(false);
          }
          this.posts.push(...res);
          this.loading.set(false);
        },
        error: (err: HttpErrorResponse) => {
          this.errorMsg.set("Posts could not be loaded");
        },
      })
    }
  }

  login(): void {
    this.authService.login();
  }
}
